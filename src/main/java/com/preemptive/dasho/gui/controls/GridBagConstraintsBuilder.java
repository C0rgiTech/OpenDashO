package com.preemptive.dasho.gui.controls;

import java.awt.GridBagConstraints;
import java.awt.Insets;

public final class GridBagConstraintsBuilder
extends GridBagConstraints {
    public GridBagConstraintsBuilder(int param1, int param2) {
        this.gridy = param1;
        this.gridx = param2;
    }

    public GridBagConstraintsBuilder fillBoth() {
        this.fill = 2;
        return this;
    }

    public GridBagConstraintsBuilder fillHorizontal() {
        this.fill = 1;
        return this;
    }

    public GridBagConstraintsBuilder anchorCenter() {
        this.anchor = 10;
        return this;
    }

    public GridBagConstraintsBuilder anchorNorth() {
        this.anchor = 11;
        return this;
    }

    public GridBagConstraintsBuilder anchorSouth() {
        this.anchor = 13;
        return this;
    }

    public GridBagConstraintsBuilder anchorNorthWest() {
        this.anchor = 15;
        return this;
    }

    public GridBagConstraintsBuilder anchorSouthEast() {
        this.anchor = 17;
        return this;
    }

    public GridBagConstraintsBuilder anchorEast() {
        this.anchor = 12;
        return this;
    }

    public GridBagConstraintsBuilder anchorWest() {
        this.anchor = 14;
        return this;
    }

    public GridBagConstraintsBuilder anchorNorthEast() {
        this.anchor = 16;
        return this;
    }

    public GridBagConstraintsBuilder expandBoth() {
        return this.weight(1.0, 1.0);
    }

    public GridBagConstraintsBuilder weight(double param1, double param3) {
        return this.weightX(param1).weightY(param3);
    }

    public GridBagConstraintsBuilder expandX() {
        return this.weightX(1.0);
    }

    public GridBagConstraintsBuilder weightX(double param1) {
        this.weightx = Math.max(0.0, param1);
        return this;
    }

    public GridBagConstraintsBuilder expandY() {
        return this.weightY(1.0);
    }

    public GridBagConstraintsBuilder weightY(double param1) {
        this.weighty = Math.max(0.0, param1);
        return this;
    }

    public GridBagConstraintsBuilder gridHeight(int param1) {
        this.gridheight = Math.max(1, param1);
        return this;
    }

    public GridBagConstraintsBuilder gridWidth(int param1) {
        this.gridwidth = Math.max(1, param1);
        return this;
    }

    public GridBagConstraintsBuilder gridSize(int param1, int param2) {
        this.gridheight = param1;
        this.gridwidth = param2;
        return this;
    }

    public GridBagConstraintsBuilder insets(Insets param1) {
        if (param1 == null) {
            this.insets = null;
            return this;
        }
        if (this.insets != null) {
            this.insets.set(param1.top, param1.left, param1.bottom, param1.right);
            return this;
        }
        this.insets = new Insets(param1.top, param1.left, param1.bottom, param1.right);
        return this;
    }

    public GridBagConstraintsBuilder insetsAll(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(param1, param1, param1, param1);
        return this;
    }

    public GridBagConstraintsBuilder insetsSymmetric(int param1, int param2) {
        param1 = Math.max(0, param1);
        param2 = Math.max(0, param2);
        this.insets = new Insets(param1, param2, param1, param2);
        return this;
    }

    public GridBagConstraintsBuilder insetsVerticalSymmetric(int param1, int param2, int param3) {
        param2 = Math.max(0, param2);
        this.insets = new Insets(Math.max(0, param1), param2, Math.max(0, param3), param2);
        return this;
    }

    public GridBagConstraintsBuilder insetsEach(int param1, int param2, int param3, int param4) {
        this.insets = new Insets(Math.max(0, param1), Math.max(0, param4), Math.max(0, param3), Math.max(0, param2));
        return this;
    }

    public GridBagConstraintsBuilder insetLeft(int param1) {
        this.insets = new Insets(0, Math.max(0, param1), 0, 0);
        return this;
    }

    public GridBagConstraintsBuilder insetRight(int param1) {
        this.insets = new Insets(0, 0, 0, Math.max(0, param1));
        return this;
    }

    public GridBagConstraintsBuilder insetHorizontal(int param1) {
        return this.insetsSymmetric(0, param1);
    }

    public GridBagConstraintsBuilder insetTop(int param1) {
        this.insets = new Insets(Math.max(0, param1), 0, 0, 0);
        return this;
    }

    public GridBagConstraintsBuilder insetTopLeft(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(param1, param1, 0, 0);
        return this;
    }

    public GridBagConstraintsBuilder insetTopRight(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(param1, 0, 0, param1);
        return this;
    }

    public GridBagConstraintsBuilder insetTopCorner(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(param1, param1, 0, param1);
        return this;
    }

    public GridBagConstraintsBuilder insetVertical(int param1) {
        return this.insetsSymmetric(param1, 0);
    }

    public GridBagConstraintsBuilder insetTopLeftBottom(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(param1, param1, param1, 0);
        return this;
    }

    public GridBagConstraintsBuilder insetVerticalRight(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(param1, 0, param1, param1);
        return this;
    }

    public GridBagConstraintsBuilder insetBottom(int param1) {
        this.insets = new Insets(0, 0, Math.max(0, param1), 0);
        return this;
    }

    public GridBagConstraintsBuilder insetBottomLeft(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(0, param1, param1, 0);
        return this;
    }

    public GridBagConstraintsBuilder insetBottomRight(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(0, 0, param1, param1);
        return this;
    }

    public GridBagConstraintsBuilder insetBottomSides(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(0, param1, param1, param1);
        return this;
    }

    public GridBagConstraintsBuilder insetAll(int param1) {
        param1 = Math.max(0, param1);
        this.insets = new Insets(param1, param1, param1, param1);
        return this;
    }

    public GridBagConstraintsBuilder setLeftInsetIfPresent(int param1) {
        return this.setLeftInset(param1);
    }

    public GridBagConstraintsBuilder setLeftInset(int param1) {
        if (this.insets == null) {
            this.insetLeft(param1);
            return this;
        }
        this.insets.left = Math.max(0, param1);
        return this;
    }
}
