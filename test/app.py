import streamlit as st
import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
import os

# 1. 页面基本设置
st.set_page_config(page_title="基于SARSA的多智能体仿真平台", layout="wide")
st.title("基于SARSA的多智能体仿真平台")
st.markdown("---")

# 2. 侧边栏：精准对接 Test.java 的参数
st.sidebar.header("⚙️ 实验参数面板")
mode = st.sidebar.radio("选择更新模式 (MODE)", [0, 1],
                        format_func=lambda x: "同步更新 (MODE 0)" if x == 0 else "异步更新 (MODE 1)")
pi_value = st.sidebar.selectbox("选择模仿概率 (pi)", [0.1, 0.5, 0.9])
r_value = st.sidebar.slider("选择背叛诱惑 (r)", 0.0, 1.0, 0.05, 0.05)

st.sidebar.markdown("---")
st.sidebar.header("📁 数据源对接")
base_path = st.sidebar.text_input("Java输出根目录", "C:\\Users\\lenovo\\Desktop\\graduate\\coutingg")

# 拼接 Test.java 中的文件夹生成逻辑
# 对应 Java: folderName = basePath + "\\Mode" + currentMode + "_Pi" + pi;
target_folder = os.path.join(base_path, f"Mode{mode}_Pi{pi_value}", "run_0")
st.sidebar.caption(f"当前监听路径:\n{target_folder}")

# 3. 主界面布局
col1, col2 = st.columns([3, 2])

with col1:
    st.subheader("📈 合作率演化曲线")
    fig, ax = plt.subplots(figsize=(8, 4))

    # 尝试寻找真实数据文件（假设你的数据列名叫 CooperationLevel）
    # 由于你的 dataPrinter 具体生成什么文件名未知，这里假设是 CoopertationLevel.txt
    txt_file = os.path.join(target_folder, "CoopertationLevel.txt")

    if os.path.exists(txt_file):
        try:
            # 读取真实数据
            data = pd.read_csv(txt_file, header=None, names=['CooperationLevel'])
            ax.plot(data['CooperationLevel'], label=f'Real Data (r={r_value})', color='blue')
            st.success(f"成功读取真实数据！共 {len(data)} 代。")
        except Exception as e:
            st.error(f"读取真实数据出错: {e}")
    else:
        # 如果还没跑出数据，就展示“演示效果”
        st.warning("尚未检测到该参数下的真实数据，当前展示【演示模式】模拟数据。")
        turns = np.linspace(0, 100000, 500)
        # 模拟：异步模式(1)比同步模式(0)的合作率更高、更稳定
        base_coop = 0.8 - (r_value * (0.6 if mode == 0 else 0.4))
        coop_levels = base_coop + np.exp(-turns / 5000) * 0.2 + np.random.normal(0, 0.01 if mode == 1 else 0.05, 500)
        coop_levels = np.clip(coop_levels, 0, 1)
        ax.plot(turns, coop_levels, label=f'Demo Data (r={r_value})', color='#ff7f0e' if mode == 0 else '#2ca02c')

    ax.set_xlabel("演化代数 (Turns)")
    ax.set_ylabel("全局合作率 (Cooperation Rate)")
    ax.set_ylim(-0.05, 1.05)
    ax.grid(True, linestyle='--', alpha=0.6)
    ax.legend()
    st.pyplot(fig)

with col2:
    st.subheader("🟩 空间斑图监控 (Snapshots)")
    st.markdown("**绿色**=合作者(C) | **红色**=背叛者(D)")

    # Test.java 中 LENGTH = 20
    grid_size = 20

    if os.path.exists(txt_file):
        st.info("提示：后续可在这里接入 Java 生成的 png/jpg 图片")
    else:
        # 演示模式：生成一个假网格，r越大红色越多
        prob_c = max(0.05, 0.9 - r_value)
        grid_data = np.random.choice([0, 1], size=(grid_size, grid_size), p=[1 - prob_c, prob_c])

        fig2, ax2 = plt.subplots(figsize=(4, 4))
        cmap = plt.cm.colors.ListedColormap(['#ff4b4b', '#4caf50'])
        ax2.imshow(grid_data, cmap=cmap)
        ax2.set_xticks([])
        ax2.set_yticks([])
        st.pyplot(fig2)