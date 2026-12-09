package com.supptic.spamguard.network;

import com.google.gson.annotations.SerializedName;

public class SanteReponse {

    @SerializedName("statut")
    private String statut;

    public String getStatut() {
        return statut;
    }
}