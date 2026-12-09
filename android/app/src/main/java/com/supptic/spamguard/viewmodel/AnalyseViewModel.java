package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.AnalyseRepository;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.EtatServeur;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;

import java.util.List;

public class AnalyseViewModel extends ViewModel {

    private final AnalyseRepository repository = AnalyseRepository.getInstance();

    private final MutableLiveData<Resultat<ReponseAnalyse>> analyseResultat = new MutableLiveData<>();
    private final MutableLiveData<Resultat<InfosModele>> infos = new MutableLiveData<>();
    private final MutableLiveData<Resultat<EtatServeur>> etatServeurLiveData = new MutableLiveData<>();

    public LiveData<List<Analyse>> getHistorique() {
        return repository.getHistorique();
    }

    public LiveData<Resultat<ReponseAnalyse>> getAnalyseResultat() {
        return analyseResultat;
    }

    public LiveData<Resultat<InfosModele>> getInfos() {
        return infos;
    }

    public LiveData<Resultat<EtatServeur>> getEtatServeur() {
        return etatServeurLiveData;
    }

    public void analyser(String texte) {
        analyseResultat.setValue(Resultat.chargement());
        repository.analyser(texte, resultat -> analyseResultat.postValue(resultat));
    }

    public void chargerInfos() {
        infos.setValue(Resultat.chargement());
        repository.infosModele(resultat -> infos.postValue(resultat));
    }

    public void verifierServeur() {
        etatServeurLiveData.setValue(Resultat.chargement());
        repository.verifierServeur(resultat -> etatServeurLiveData.postValue(resultat));
    }

    public void viderHistorique() {
        repository.viderHistorique();
    }
}
