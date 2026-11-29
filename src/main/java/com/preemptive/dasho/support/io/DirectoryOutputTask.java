package com.preemptive.dasho.support.io;
import com.preemptive.dasho.support.io.AbstractClassArchive;
import com.preemptive.dasho.project.rules.ResourceFileFilter;


import com.preemptive.dasho.project.rules.ArtifactEntryFilter;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.support.io.FileSystemArchive;
import com.preemptive.dasho.support.io.FileTreeExtractor;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.logging.ReportGenerator;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.engine.TransformationStep;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.util.zip.ZipFile;

public final class DirectoryOutputTask
extends TransformationStep {
    private final File destination;

    public DirectoryOutputTask(LogPrintStream param1, ClassRepository param2, ProjectConfig param3, ReportGenerator param4) throws IOException {
        super(param1, param2, param3, param4);
        File v5 = param3.getLibraryDirectory();
        if (v5 == null) {
            v5 = this.resolveFile("dashoed");
            param1.printMessage(new InvalidInputException("No destination specified, using " + v5.getPath()));
        }
        this.destination = FileUtils.validateDirectory(v5);
        if (param3.isKeepPublicApiEnabled()) {
            throw new DashOError("PreMark requires the destination be a jar");
        }
        if (!param3.isMavenProject()) {
            return;
        }
        throw new DashOError("Signing requires the destination be a jar");
    }

    @Override
    public final void execute() throws DashOException {
        TaskProgressReporter.reportError(Messages.OUTPUT_MERGED_DIRECTORY);
        DashoCommandRuntime.analyzeReportFile(this.destination, this.sourceRoot);
        this.deleteFile(this.destination);
        if (this.config.isControlFlowEnabled()) {
            this.logDestination();
        }
        this.moveFile(this.destination, true);
    }

   private final void logDestination() {
      var v1 = DashoCommandRuntime.classRepository.getInputOptions();
      var v2 = v1.addArchive(this.config.getSecondaryReportFile(), this.config);
      boolean v3 = false;

      for (AbstractClassArchive v5 : v1) {
         if (v5 != v2) {
            File v6 = v5.getFile();

            try {
               if (v5 instanceof FileSystemArchive) {
                  FileTreeExtractor.copyTree(v6, this.destination, new ResourceFileFilter(!v3), this.fileVisitor);
                  if (!v3) {
                     v3 = new File(v6, "META-INF/MANIFEST.MF").exists();
                     if (v3) {
                        this.log.printMessage(new InvalidInputException("Copied manifest file from " + v6));
                     }
                  }
               } else {
                  FileTreeExtractor.extractZip(v5.getZipFile(), this.destination, new ArtifactEntryFilter(!v3), this.fileVisitor);
                  if (!v3) {
                     ZipFile var10000 = v5.getZipFile();
                     byte var10002 = 1;
                     byte var10001 = 2;
                     var10002 = 10;
                     var10002 = 10;
                     var10001 = 20;
                     var10002 = 4;
                     var10001 = 4;
                     v3 = var10000.getEntry("META-INF/MANIFEST.MF") != null;
                     if (v3) {
                        this.log.printMessage(new InvalidInputException("Copied manifest file from " + v6));
                     }
                  }
               }
            } catch (IOException var8) {
               throw new DashOError("Error copying files from " + v6, var8);
            }
         }
      }
   }
}
