package com.rent2ride.app.di

import com.rent2ride.app.data.repository.*
import com.rent2ride.app.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
    @Binds @Singleton abstract fun bindVehicleRepository(impl: VehicleRepositoryImpl): VehicleRepository
    @Binds @Singleton abstract fun bindBookingRepository(impl: BookingRepositoryImpl): BookingRepository
    @Binds @Singleton abstract fun bindFeedbackRepository(impl: FeedbackRepositoryImpl): FeedbackRepository
    @Binds @Singleton abstract fun bindOfferRepository(impl: OfferRepositoryImpl): OfferRepository
    @Binds @Singleton abstract fun bindAiRepository(impl: AiRepositoryImpl): AiRepository
    @Binds @Singleton abstract fun bindPaymentRepository(impl: PaymentRepositoryImpl): PaymentRepository
    @Binds @Singleton abstract fun bindOwnerRepository(impl: OwnerRepositoryImpl): OwnerRepository
}
