package com.vetclinic;

import com.vetclinic.ui.MainFrame;
import com.vetclinic.ui.UITheme;

import javax.swing.*;

/**
 * GUI entry point for the Veterinary Clinic Management System using javax.swing.
 */
public class GuiMain {

    public static void main(String[] args) {
        UITheme.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
