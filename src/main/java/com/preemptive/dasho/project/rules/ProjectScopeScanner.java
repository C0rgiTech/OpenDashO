package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.logging.DiagnosticReporter;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.support.text.StringUtils;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProjectScopeScanner {
    private static final Pattern PROJECT_PATTERN = Pattern.compile("project\\s*\\(\\s*[\",']:(.+?)[\",']\\s*\\)");
    private List<String> lines;
    private DiagnosticReporter handler;
    private boolean inBlock = false;
    private boolean inProject = false;
    public int braceDepth = 0;
    private String projectName = null;

    public ProjectScopeScanner(List<String> param1, DiagnosticReporter param2) {
        this.lines = param1;
        this.handler = param2;
    }

    public void scan() {
        for (int v1 = 0; v1 < this.lines.size(); ++v1) {
            String v2 = this.lines.get(v1);
            if (this.inProject || this.inBlock) {
                if (this.handler.matches(v1, v2, this.projectName)) break;
                v2 = HtmlTextUtils.stripProtocolPrefix(v2);
                if (this.inBlock) {
                    this.braceDepth += StringUtils.indexOfChar(v2, '{') - StringUtils.indexOfChar(v2, '}');
                    if (this.braceDepth > 0) continue;
                    this.projectName = null;
                    this.inBlock = false;
                    this.inProject = false;
                    continue;
                }
                this.braceDepth = StringUtils.indexOfChar(v2, '{');
                if (this.braceDepth <= 0) continue;
                this.inBlock = true;
                this.braceDepth -= StringUtils.indexOfChar(v2, '}');
                continue;
            }
            String v3 = this.matchProjectName(v2);
            if (v3 != null) {
                this.projectName = v3;
                this.inProject = true;
                if (this.handler.matches(v1, v2, this.projectName)) break;
                v2 = HtmlTextUtils.stripProtocolPrefix(v2.substring(v2.indexOf(this.projectName)));
                this.braceDepth = StringUtils.indexOfChar(v2, '{');
                if (this.braceDepth <= 0) continue;
                this.inBlock = true;
                this.braceDepth -= StringUtils.indexOfChar(v2, '}');
                continue;
            }
            if (this.handler.matches(v1, v2, this.projectName)) break;
        }
    }

    private final String matchProjectName(String param1) {
        Matcher v2 = PROJECT_PATTERN.matcher(param1.trim());
        return v2.lookingAt() ? v2.group(1) : null;
    }
}
