package com.supptic.spamguard.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.supptic.spamguard.model.AnalyseSms;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HistoriqueRepository {
    private static final String PREFERENCES = "spamguard";
    private static final String CLE_HISTORIQUE = "analyses";

    public void enregistrer(Context context, AnalyseSms analyse) {
        JSONArray ancienHistorique = lireJson(context);
        JSONArray nouvelHistorique = new JSONArray();

        try {
            JSONObject element = new JSONObject();
            element.put("texte", analyse.getTexte());
            element.put("spam", analyse.isSpam());
            element.put("probabiliteSpam", analyse.getProbabiliteSpam());
            element.put("dateAnalyse", analyse.getDateAnalyse());

            nouvelHistorique.put(element);

            for (int i = 0; i < ancienHistorique.length(); i++) {
                nouvelHistorique.put(ancienHistorique.get(i));
            }

            preferences(context).edit()
                    .putString(CLE_HISTORIQUE, nouvelHistorique.toString())
                    .apply();
        } catch (JSONException e) {
            throw new IllegalStateException("Impossible d'enregistrer l'analyse", e);
        }
    }

    public List<AnalyseSms> obtenirToutes(Context context) {
        List<AnalyseSms> analyses = new ArrayList<>();
        JSONArray historique = lireJson(context);

        try {
            for (int i = 0; i < historique.length(); i++) {
                JSONObject element = historique.getJSONObject(i);

                analyses.add(new AnalyseSms(
                        element.getString("texte"),
                        element.getBoolean("spam"),
                        element.getDouble("probabiliteSpam"),
                        element.getLong("dateAnalyse")
                ));
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Impossible de lire l'historique", e);
        }

        return analyses;
    }

    public void effacer(Context context) {
        preferences(context).edit().remove(CLE_HISTORIQUE).apply();
    }

    private JSONArray lireJson(Context context) {
        String contenu = preferences(context).getString(CLE_HISTORIQUE, "[]");

        try {
            return new JSONArray(contenu);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}