package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public class EtatServeur {
    @SerializedName("statut")
    private String statut;

    public String getStatut() {
        return statut;
    }
}

