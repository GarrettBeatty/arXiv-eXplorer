package com.gbeatty.arxivexplorer.settings;

class SettingsPresenter {

    private final SettingsView view;

    SettingsPresenter(SettingsView view) {
        this.view = view;
    }

    void deleteDownloadedPapersClicked() {
        view.deleteDownloadedPapers();
    }

    void dashboardPreferencesClicked() {
        view.goToDashboardPreferences();
    }
}
