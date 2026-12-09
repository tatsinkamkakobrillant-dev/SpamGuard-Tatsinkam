package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.AndroidViewModel;

import com.supptic.spamguard.data.HistoriqueRepository;
import com.supptic.spamguard.model.AnalyseSms;

import android.app.Application;

import java.util.List;

public class HistoriqueViewModel extends AndroidViewModel {

    private final HistoriqueRepository repository;
    private final MutableLiveData<List<AnalyseSms>> historique =
            new MutableLiveData<>();

    public HistoriqueViewModel(Application application) {
        super(application);
        this.repository = new HistoriqueRepository();
        chargerHistorique();
    }

    public LiveData<List<AnalyseSms>> getHistorique() {
        return historique;
    }

    public void chargerHistorique() {
        historique.setValue(repository.obtenirToutes(getApplication()));
    }
    public void enregistrerAnalyse(AnalyseSms analyse) {
        repository.enregistrer(getApplication(), analyse);
        chargerHistorique();
    }
    public void supprimerHistorique() {
        repository.effacer(getApplication());
        chargerHistorique();
    }
}
