package com.pe.terapia.di

import com.pe.terapia.data.remote.firebase.GeminiDataSource
import com.pe.terapia.data.remote.firebase.GeminiRecomendadorDataSource
import com.pe.terapia.data.repository.ChatRepositoryImpl
import com.pe.terapia.data.repository.RecomendadorMaterialRepositoryImpl
import com.pe.terapia.domain.repository.ChatRepository
import com.pe.terapia.domain.repository.RecomendadorMaterialRepository
import com.pe.terapia.domain.usecase.chat.EnviarMensajeChatUseCase
import com.pe.terapia.domain.usecase.recursos.ObtenerRecomendacionesPsicoeducativasUseCase
import com.pe.terapia.domain.usecase.recursos.GuardarValoracionPsicoeducativaUseCase
import com.pe.terapia.domain.usecase.recursos.ObtenerValoracionesPsicoeducativasUseCase
import com.pe.terapia.presentation.recursos.RecomendadorPsicoeducativoViewModel
import com.pe.terapia.presentation.home.paciente.chat.TerapiaChatViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val chatModule = module {
    single { GeminiDataSource() }
    single<ChatRepository> { ChatRepositoryImpl(get()) }
    factory { EnviarMensajeChatUseCase(get()) }
    viewModel { TerapiaChatViewModel(get()) }
    single { GeminiRecomendadorDataSource() }
    single<RecomendadorMaterialRepository> { RecomendadorMaterialRepositoryImpl(get()) }
    factory { ObtenerRecomendacionesPsicoeducativasUseCase(get()) }
    factory { ObtenerValoracionesPsicoeducativasUseCase(get()) }
    factory { GuardarValoracionPsicoeducativaUseCase(get()) }
    viewModel { RecomendadorPsicoeducativoViewModel(get(), get(), get(), get()) }
}
