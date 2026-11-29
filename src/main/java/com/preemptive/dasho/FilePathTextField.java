package com.preemptive.dasho;

import com.preemptive.dasho.FileImportHandler;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.TreeTransferHandler;
import java.io.File;
import java.util.List;
import javax.swing.JTextField;

public class FilePathTextField
extends JTextField
implements FileImportHandler {
    public final FileProvider fileProvider;

    public FilePathTextField(FileProvider param1) {
        this.fileProvider = param1;
        this.setTransferHandler(new TreeTransferHandler(this.getTransferHandler()));
    }

    @Override
    public void acceptDroppedFiles(List<File> param1) {
        File v2;
        String v3;
        if (!param1.isEmpty() && !(v3 = FileUtils.getRelativePathOrAbsolute(v2 = this.fileProvider == null ? null : this.fileProvider.getBaseDirectory(), param1.get(0))).equals(this.getText())) {
            this.setText(v3);
        }
    }

    public static interface FileProvider {
        public File getBaseDirectory();
    }
}

