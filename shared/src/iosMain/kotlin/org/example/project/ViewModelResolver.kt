package org.example.project

import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ObjCClass
import kotlinx.cinterop.getOriginalKotlinClass
import org.koin.core.annotation.KoinInternalApi
import org.koin.mp.KoinPlatform
import org.koin.viewmodel.factory.KoinViewModelFactory
import kotlin.reflect.KClass

@OptIn(KoinInternalApi::class)
@BetaInteropApi
@Throws(IllegalArgumentException::class)
fun ViewModelStore.resolveViewModel(
    modelClass: ObjCClass,
    key: String?,
    extras: CreationExtras? = null,
): ViewModel {
    @Suppress("UNCHECKED_CAST")
    val vmClass = getOriginalKotlinClass(modelClass) as? KClass<ViewModel>
    require(vmClass != null) { "The modelClass parameter must be a ViewModel type." }

    val finalExtras =
        extras
            ?: (this as? HasDefaultViewModelProviderFactory)?.defaultViewModelCreationExtras
            ?: CreationExtras.Empty

    val factory =
        KoinViewModelFactory(
            vmClass,
            KoinPlatform.getKoin().scopeRegistry.rootScope,
            null,
            null,
        )
    val provider = ViewModelProvider.create(this, factory, finalExtras)

    return key?.let { provider[key, vmClass] } ?: provider[vmClass]
}
