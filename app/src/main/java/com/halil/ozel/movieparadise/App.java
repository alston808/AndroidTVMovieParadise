package com.halil.ozel.movieparadise;

import android.app.Application;

import com.halil.ozel.movieparadise.dagger.components.ApplicationComponent;
import com.halil.ozel.movieparadise.dagger.components.DaggerApplicationComponent;
import com.halil.ozel.movieparadise.dagger.modules.ApplicationModule;
import com.halil.ozel.movieparadise.dagger.modules.HttpClientModule;
import com.halil.ozel.movieparadise.data.api.ApiKeyInterceptor;
import com.halil.ozel.movieparadise.data.library.LibraryStore;

public class App extends Application {

    private static App instance;
    private ApplicationComponent applicationComponent;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // Creates Dagger Graph
        applicationComponent = DaggerApplicationComponent.builder()
                .applicationModule(new ApplicationModule(this))
                .httpClientModule(new HttpClientModule())
                .build();

        applicationComponent.inject(this);

        // A key entered in Settings wins over the build-time key.
        ApiKeyInterceptor.setKeyOverride(LibraryStore.get(this).getTmdbKeyOverride());
    }

    public static App instance() {
        return instance;
    }

    public ApplicationComponent appComponent() {
        return applicationComponent;
    }
}
