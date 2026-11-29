package com.preemptive.dasho;

import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.VersionControlFileFilter;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.jar.Manifest;

public final class AspNetFileFilter
extends FileExtensionFilter {
    private static final AspNetFileFilter INSTANCE = new AspNetFileFilter();
    private static final Set<String> EXTENSIONS = new HashSet<String>(){
        {
            this.add(".afm");
            this.add(".asax");
            this.add(".ascx");
            this.add(".ashx");
            this.add(".asp");
            this.add(".aspx");
            this.add(".bat");
            this.add(".bitmap");
            this.add(".bmp");
            this.add(".c");
            this.add(".cc");
            this.add(".chm");
            this.add(".class");
            this.add(".com");
            this.add(".cmd");
            this.add(".cpp");
            this.add(".cs");
            this.add(".csh");
            this.add(".css");
            this.add(".csv");
            this.add(".cxx");
            this.add(".dib");
            this.add(".docx");
            this.add(".dox");
            this.add(".dsp");
            this.add(".dsw");
            this.add(".ear");
            this.add(".exe");
            this.add(".fdf");
            this.add(".gif");
            this.add(".gz");
            this.add(".h");
            this.add(".hlp");
            this.add(".hpp");
            this.add(".htm");
            this.add(".html");
            this.add(".hxx");
            this.add(".i");
            this.add(".ico");
            this.add(".icon");
            this.add(".ilk");
            this.add(".inl");
            this.add(".jad");
            this.add(".java");
            this.add(".jnlp");
            this.add(".jpeg");
            this.add(".jpg");
            this.add(".js");
            this.add(".jse");
            this.add(".ksh");
            this.add(".lib");
            this.add(".mak");
            this.add(".mdb");
            this.add(".mdp");
            this.add(".mp3");
            this.add(".mp4");
            this.add(".mpeg");
            this.add(".mpeg1");
            this.add(".mpeg2");
            this.add(".mpeg4");
            this.add(".mpg");
            this.add(".msi");
            this.add(".msp");
            this.add(".obj");
            this.add(".ocx");
            this.add(".odb");
            this.add(".odf");
            this.add(".odg");
            this.add(".odh");
            this.add(".odl");
            this.add(".odm");
            this.add(".odp");
            this.add(".ods");
            this.add(".odt");
            this.add(".oth");
            this.add(".pch");
            this.add(".pcx");
            this.add(".pdb");
            this.add(".pdf");
            this.add(".pfm");
            this.add(".png");
            this.add(".ppt");
            this.add(".pptx");
            this.add(".resx");
            this.add(".rtf");
            this.add(".s");
            this.add(".sdl");
            this.add(".sdm");
            this.add(".sh");
            this.add(".shtml");
            this.add(".slk");
            this.add(".sln");
            this.add(".svg");
            this.add(".tar");
            this.add(".tif");
            this.add(".tiff");
            this.add(".tlh");
            this.add(".tli");
            this.add(".ttf");
            this.add(".vbe");
            this.add(".vbs");
            this.add(".vcproj");
            this.add(".vddproj");
            this.add(".vdp");
            this.add(".vdproj");
            this.add(".vdx");
            this.add(".vob");
            this.add(".vsd");
            this.add(".vsmacros");
            this.add(".vspolicy");
            this.add(".vspolicycache");
            this.add(".vspolicydef");
            this.add(".vspscc");
            this.add(".vss");
            this.add(".vsscc");
            this.add(".vssscc");
            this.add(".vstemplate");
            this.add(".vsz");
            this.add(".war");
            this.add(".wav");
            this.add(".wma");
            this.add(".wsdl");
            this.add(".wsf");
            this.add(".wsh");
            this.add(".xbm");
            this.add(".xhtml");
            this.add(".xml");
            this.add(".xsd");
            this.add(".xsf");
            this.add(".xsl");
            this.add(".xslt");
            this.add(".xwd");
            this.add(".zip");
        }
    };

    public static AspNetFileFilter getInstance() {
        return INSTANCE;
    }

    private AspNetFileFilter() {
    }

    @Override
    public boolean accept(File param1) {
        boolean v2 = VersionControlFileFilter.getInstance().accept(param1);
        if (!v2) return v2;
        if (param1.isDirectory()) return v2;
        String v3 = param1.getName();
        int v4 = v3.lastIndexOf(46);
        if (v4 >= 0) {
            if (EXTENSIONS.contains(v3.substring(v4).toLowerCase(Locale.ROOT))) return false;
            boolean bl = true;
            v2 = bl;
        }
        if (!v2) return false;
        if (!AspNetFileFilter.accept2(param1)) return false;
        return true;
    }

    private static boolean accept2(File param0) {
        boolean bl;
        if (FileUtils.isClassFile(param0)) {
            return true;
        }
        try {
            new Manifest(new BufferedInputStream(new FileInputStream(param0)));
            bl = true;
        }
        catch (IOException iOException) {
            return false;
        }
        return bl;
    }

    @Override
    public String getDescription() {
        return "Manifest Files";
    }
}

