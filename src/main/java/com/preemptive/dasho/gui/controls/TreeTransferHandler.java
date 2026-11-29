package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.support.io.FileImportHandler;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.InputEvent;
import java.io.IOException;
import java.util.List;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.TransferHandler;

public class TreeTransferHandler
extends TransferHandler {
    private final TransferHandler delegate;

    public TreeTransferHandler(TransferHandler param1) {
        this.delegate = param1;
    }

    @Override
    public boolean canImport(JComponent param1, DataFlavor[] param2) {
        boolean bl;
        block4: {
            if (param1.isEnabled() && param1 instanceof FileImportHandler) {
                DataFlavor v5;
                int v3 = param2.length;
                int v4 = 0;
                boolean bl2 = true;
                do {
                    if (!bl2 || (bl2 = false) || !true) {
                        ++v4;
                    }
                    if (v4 >= v3) break block4;
                } while (!(v5 = param2[v4]).equals(DataFlavor.javaFileListFlavor));
                return true;
            }
        }
        if (this.delegate == null) {
            bl = super.canImport(param1, param2);
            return bl;
        }
        bl = this.delegate.canImport(param1, param2);
        return bl;
    }

    @Override
    public boolean importData(JComponent param1, Transferable param2) {
        boolean bl;
        if (param1 instanceof FileImportHandler && param2.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
            Exception v32 = null;
            try {
                ((FileImportHandler)((Object)param1)).acceptDroppedFiles((List)param2.getTransferData(DataFlavor.javaFileListFlavor));
                return true;
            }
            catch (IOException exception) {
                throw new RuntimeException(v32);
            }
            catch (UnsupportedFlavorException v32x) {
                // empty catch block
            }
            throw new RuntimeException(v32);
        }
        if (this.delegate != null) {
            bl = this.delegate.importData(param1, param2);
            return bl;
        }
        bl = super.importData(param1, param2);
        return bl;
    }

    @Override
    public void exportAsDrag(JComponent param1, InputEvent param2, int param3) {
        if (this.delegate == null) {
            super.exportAsDrag(param1, param2, param3);
        } else {
            this.delegate.exportAsDrag(param1, param2, param3);
        }
    }

    @Override
    public void exportToClipboard(JComponent param1, Clipboard param2, int param3) {
        if (this.delegate == null) {
            super.exportToClipboard(param1, param2, param3);
            return;
        }
        this.delegate.exportToClipboard(param1, param2, param3);
    }

    @Override
    public int getSourceActions(JComponent param1) {
        int n;
        if (this.delegate == null) {
            n = super.getSourceActions(param1);
            return n;
        }
        n = this.delegate.getSourceActions(param1);
        return n;
    }

    @Override
    public Icon getVisualRepresentation(Transferable param1) {
        Icon icon;
        if (this.delegate == null) {
            icon = super.getVisualRepresentation(param1);
            return icon;
        }
        icon = this.delegate.getVisualRepresentation(param1);
        return icon;
    }
}
