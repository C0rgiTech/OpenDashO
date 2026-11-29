package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.app.ProcessRunner;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;

public class ExternalEditorLauncher {
    private String editorCommand;
    private static final Platform osDetector = PlatformUtils.getInstance();
    private boolean explicitEditorEnabled;

    public void setExplicitEditorEnabled(boolean param1) {
        this.explicitEditorEnabled = param1;
    }

    public void setEditorCommand(String param1) {
        this.editorCommand = param1;
    }

    public final void openWithDefaultEditor(File param1, File param2) throws IOException {
        String v3 = this.editorCommand;
        if (v3 == null) {
            if (osDetector.isWindows()) {
                v3 = ProcessRunner.captureOutput(new String[]{"notepad.exe"});
            } else if (osDetector.isMacOs()) {
                v3 = this.getEditorCommand();
            }
        }
        this.launchEditor(v3, param1, param2);
    }

    private final String getEditorCommand() {
        if (!new File("/System/Applications/TextEdit.app").exists()) return "/Applications/TextEdit.app";
        return "/System/Applications/TextEdit.app";
    }

    private final void launchEditor(String param1, File param2, File param3) throws IOException {
        String v4 = param3.getPath();
        if (param1 == null) {
            if (osDetector.isWindows()) {
                this.executeCommand(new String[]{"rundll32", "url.dll,FileProtocolHandler", v4});
                return;
            }
        } else {
            if (osDetector.isMacOs() && FileUtils.hasExtensionName(param1, ".app")) {
                this.executeCommand(new String[]{"open", "-a", param1, v4});
                return;
            }
            ProcessRunner v5 = new ProcessRunner(param1);
            v5.setVerbose(this.explicitEditorEnabled);
            v5.runIn(param2, v4);
            return;
        }
        if (!osDetector.isMacOs()) {
            Toolkit.getDefaultToolkit().beep();
            return;
        }
        this.executeCommand(new String[]{"open", v4});
    }

    private final void executeCommand(String[] param1) throws IOException {
        if (this.explicitEditorEnabled) {
            System.out.println("Executing:");
            int v2 = param1.length;
            for (int v3 = 0; v3 < v2; ++v3) {
                String v4 = param1[v3];
                System.out.print("[");
                System.out.print(v4);
                System.out.print("] ");
            }
            System.out.println();
        }
        Runtime.getRuntime().exec(param1);
    }
}
