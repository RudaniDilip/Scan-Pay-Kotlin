package com.dilip.scanpay.di

import android.content.Context
import androidx.room.Room
import com.dilip.scanpay.data.AppDatabase
import com.dilip.scanpay.payment.PaymentGateway
import com.dilip.scanpay.payment.SimulatedGateway
import com.dilip.scanpay.sync.BackendApi
import com.dilip.scanpay.sync.FakeBackendApi
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {
    @Binds abstract fun gateway(impl: SimulatedGateway): PaymentGateway
    @Binds abstract fun backend(impl: FakeBackendApi): BackendApi
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "scanpay.db").build()

    @Provides fun productDao(db: AppDatabase) = db.productDao()
    @Provides fun cartDao(db: AppDatabase) = db.cartDao()
    @Provides fun transactionDao(db: AppDatabase) = db.transactionDao()
}
