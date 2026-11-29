package com.preemptive.dasho;

import com.preemptive.dasho.FileImportHandler;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.HelpContentView;
import com.preemptive.dasho.ListModelAdapter;
import com.preemptive.dasho.TreeTransferHandler;
import java.io.File;
import java.util.List;
import javax.swing.JList;
import javax.swing.JViewport;

public class HelpFileList
extends JList
implements FileImportHandler {
    public final HelpContentView helpContentView;
    public final ListModelAdapter fileListModel;

    public HelpFileList(HelpContentView param1, ListModelAdapter param2) {
        super(param2);
        this.helpContentView = param1;
        this.fileListModel = param2;
        this.setTransferHandler(new TreeTransferHandler(this.getTransferHandler()));
    }

    @Override
    public void acceptDroppedFiles(List<File> param1) {
        File v2 = this.helpContentView.getProject().getDoxFile();
        boolean v3 = false;
        int v4 = -1;
        for (File v6 : param1) {
            var v7 = this.createEntry(v2, v6);
            v3 |= this.containsEntry(v7);
            v4 = this.getImportIndex(v7);
        }
        if (v4 >= 0) {
            this.setSelectedIndex(v4);
            this.ensureIndexIsVisible(v4);
        }
        if (v3) {
            this.reload();
        }
    }

    public Object createEntry(File param1, File param2) {
        return FileUtils.getRelativePathOrAbsolute(param1, param2);
    }

    public boolean containsEntry(Object param1) {
        return this.fileListModel.addIfAbsent(param1);
    }

    public int getImportIndex(Object param1) {
        return this.fileListModel.indexOf(param1);
    }

    public void reload() {
        this.helpContentView.refresh();
        this.helpContentView.updateActions();
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        if (this.getParent() instanceof JViewport) {
            JViewport v1 = (JViewport)this.getParent();
            return v1.getHeight() > this.getPreferredSize().height;
        }
        return false;
    }
}

