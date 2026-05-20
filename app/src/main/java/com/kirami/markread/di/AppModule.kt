package com.kirami.markread.di

import android.app.Application
import com.kirami.markread.data.database.DocumentStore
import com.kirami.markread.data.file.FileManager
import com.kirami.markread.data.repository.DocumentRepositoryImpl
import com.kirami.markread.domain.repository.DocumentRepository
import com.kirami.markread.domain.usecase.DeleteDocumentByIdUseCase
import com.kirami.markread.domain.usecase.GetDocumentUseCase
import com.kirami.markread.domain.usecase.GetDocumentsUseCase
import com.kirami.markread.domain.usecase.ImportDocumentFromUriUseCase
import com.kirami.markread.domain.usecase.UpdateReadingProgressUseCase
import com.kirami.markread.ui.home.HomeViewModel
import com.kirami.markread.ui.reader.ReaderViewModel
import com.kirami.markread.ui.settings.SettingsViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val databaseModule = module {
    single { DocumentStore(androidContext()) }
}

val repositoryModule = module {
    single<DocumentRepository> { DocumentRepositoryImpl(get(), get()) }
}

val fileManagerModule = module {
    single { FileManager(androidApplication()) }
}

val useCaseModule = module {
    factory { GetDocumentsUseCase(get()) }
    factory { GetDocumentUseCase(get()) }
    factory { ImportDocumentFromUriUseCase(get()) }
    factory { DeleteDocumentByIdUseCase(get()) }
    factory { UpdateReadingProgressUseCase(get()) }
}

val viewModelModule = module {
    viewModel { HomeViewModel(get(), get(), get()) }
    viewModel { params -> ReaderViewModel(params.get(), get(), get()) }
    viewModel { SettingsViewModel(get()) }
}

val appModule = module {
    single {
        androidApplication().getSharedPreferences("markread_prefs", Application.MODE_PRIVATE)
    }
}