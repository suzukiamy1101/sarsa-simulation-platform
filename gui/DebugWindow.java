package com.example.sarsasimulationplatform.gui;

import com.example.sarsasimulationplatform.entity.World;
import com.example.sarsasimulationplatform.graphic.Painter;

import javax.swing.*;
import java.awt.*;

public class DebugWindow extends JFrame {

    public static final int MarginWith = 40;
    World world;

    public DebugWindow(World world) {
        super();
        this.world = world;
    }

    /**
     * 绘图，红色方块代表合作者，蓝色背叛者，紫色采取居中策略的人，黑色空位
     */
    public void paint(Graphics g) {
        super.paint(g);
        g.drawImage(
                Painter.getPDGameImage(getWidth() - MarginWith * 2, getHeight()
                        - MarginWith * 2, world), MarginWith, MarginWith, null);
    }

}

