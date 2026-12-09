package com.supptic.spamguard.model;

public class AnalyseSms {
    private final String texte;
    private final boolean spam;
    private final double probabiliteSpam;
    private final long dateAnalyse;

    public AnalyseSms(String texte, boolean spam,
                      double probabiliteSpam, long dateAnalyse) {
        this.texte = texte;
        this.spam = spam;
        this.probabiliteSpam = probabiliteSpam;
        this.dateAnalyse = dateAnalyse;
    }

    public String getTexte() {
        return texte;
    }

    public boolean isSpam() {
        return spam;
    }

    public String getLabel() {
        return spam ? "spam" : "ham";
    }

    public double getProbabiliteSpam() {
        return probabiliteSpam;
    }

    public long getDateAnalyse() {
        return dateAnalyse;
    }
}
