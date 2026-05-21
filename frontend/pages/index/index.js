// 封装请求
const baseUrl = "http://localhost:8080";

function request(url, method, data) {
  return new Promise((resolve, reject) => {
    console.log("👉 发送请求：", url, "| method:", method, "| data:", data);
    wx.request({
      url: baseUrl + url,
      method: method,
      data: data,
      timeout: 10000, // 单请求10秒超时
      success: res => {
        console.log("✅ 请求成功：", url, "| 返回：", res);
        if (res.statusCode === 200) resolve(res.data);
        else reject(res);
      },
      fail: err => {
        console.error("❌ 请求失败：", url, err);
        if (err.errMsg && err.errMsg.includes("timeout")) {
          wx.showToast({ title: "请求超时", icon: "none", duration: 3000 });
        } else {
          wx.showToast({ title: "请求失败", icon: "error" });
        }
        reject(err);
      }
    });
  });
}

Page({
  data: { stageList: [] },

  onLoad() {
    console.log("======== 页面加载 ========");
    this.getStageData();
  },

  async getStageData() {
    console.log("🔍 开始加载页面数据...");
    try {
      const res = await request("/stage/getStage?userId=1", "GET");
      if (res.code === 200) {
        const list = res.data.map(item => ({ ...item, expanded: false }));
        this.setData({ stageList: list });
        console.log("✅ 数据加载完成：", list);
      } else {
        wx.showToast({ title: res.message || "加载失败", icon: "error" });
      }
    } catch (e) {
      console.error("❌ 数据加载失败：", e);
      wx.showToast({ title: "网络异常/接口超时", icon: "error" });
    }
  },

  toggleStageExpand(e) {
    const id = e.currentTarget.dataset.id;
    console.log("👉 切换展开/收起：stageId=" + id);
    const list = this.data.stageList.map(item => {
      if (item.id === id) item.expanded = !item.expanded;
      return item;
    });
    this.setData({ stageList: list });
  },

  async toggleTask(e) {
    const taskId = e.currentTarget.dataset.taskId;
    console.log("👉 点击任务：taskId=" + taskId);

    let task = null;
    this.data.stageList.forEach(s => {
      const t = s.tasks.find(x => x.id === taskId);
      if (t) task = t;
    });

    if (!task) {
      console.warn("⚠️ 找不到任务：" + taskId);
      return;
    }

    try {
      await request("/stage/updateCompleted", "POST", {
        taskId: taskId,
        userId: 1,
        completed: !task.completed
      });
      console.log("✅ 任务状态更新成功");
      wx.showToast({ title: "状态已更新", icon: "success" });
      this.getStageData();
    } catch (e) {
      console.error("❌ 任务更新失败：", e);
      wx.showToast({ title: "更新失败", icon: "error" });
    }
  },

  uploadFile(e) {
    const stageId = e.currentTarget.dataset.stageId;
    console.log("👉 准备上传文件：stageId=" + stageId);
    const that = this;

    wx.chooseMessageFile({
      count: 1,
      type: "file",
      success: res => {
        const filePath = res.tempFiles[0].path;
        console.log("✅ 选择文件成功：", filePath);
        wx.showLoading({ title: "上传中..." });

        wx.uploadFile({
          url: baseUrl + "/stage/upload",
          filePath: filePath,
          name: "file",
          formData: { userId: 1, stageId: stageId },
          timeout: 15000,
          success: async uploadRes => {
            console.log("✅ 文件上传返回：", uploadRes);
            try {
              const data = JSON.parse(uploadRes.data);
              console.log("✅ 解析上传结果：", data);
              if (data.code === 200) {
                wx.showLoading({ title: "AI批阅中..." });
                await that.autoCompleteStageTasks(stageId);
                wx.hideLoading();
                wx.showToast({ title: "上传完成，阶段已自动完成", icon: "success" });
                that.getStageData();
              } else {
                wx.hideLoading();
                wx.showToast({ title: data.message || "上传失败", icon: "error" });
              }
            } catch (e) {
              wx.hideLoading();
              console.error("❌ 上传处理异常：", e);
              wx.showToast({ title: "上传成功但处理异常", icon: "none" });
              that.getStageData();
            }
          },
          fail: err => {
            wx.hideLoading();
            console.error("❌ 上传接口失败：", err);
            wx.showToast({ title: err.errMsg.includes("timeout") ? "上传超时" : "上传失败", icon: "error" });
          }
        });
      },
      fail: err => { console.error("❌ 选择文件失败：", err); }
    });
  },

  async autoCompleteStageTasks(stageId) {
    console.log("👉 开始自动完成阶段任务：stageId=" + stageId);
    const stage = this.data.stageList.find(s => s.id == stageId);
    if (!stage || !stage.tasks || stage.tasks.length === 0) {
      console.log("⚠️ 当前阶段没有任务可完成");
      return;
    }

    const tasks = stage.tasks.filter(t => !t.completed);
    if (tasks.length === 0) {
      console.log("✅ 所有任务已完成");
      return;
    }

    for (let t of tasks) {
      try {
        console.log("👉 正在完成任务：" + t.id);
        await request("/stage/updateCompleted", "POST", {
          taskId: t.id,
          userId: 1,
          completed: true
        });
        await new Promise(resolve => setTimeout(resolve, 500));
      } catch (e) {
        console.error("❌ 任务更新失败：" + t.id, e);
      }
    }
    console.log("🎉 所有任务自动完成！");
  }
});