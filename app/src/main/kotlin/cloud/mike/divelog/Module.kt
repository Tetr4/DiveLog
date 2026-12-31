package cloud.mike.divelog

import cloud.mike.divelog.data.dataModule
import cloud.mike.divelog.localization.errors.ErrorService
import cloud.mike.divelog.ui.backup.BackupViewModel
import cloud.mike.divelog.ui.dive.detail.DiveDetailViewModel
import cloud.mike.divelog.ui.dive.edit.DiveEditViewModel
import cloud.mike.divelog.ui.home.HomeViewModel
import cloud.mike.divelog.ui.imports.ImportViewModel
import cloud.mike.divelog.ui.location.edit.LocationEditViewModel
import cloud.mike.divelog.ui.location.map.LocationMapViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = dataModule + module {
    singleOf(::ErrorService)
    viewModelOf(::HomeViewModel)
    viewModelOf(::DiveDetailViewModel)
    viewModelOf(::ImportViewModel)
    viewModelOf(::DiveEditViewModel)
    viewModelOf(::BackupViewModel)
    viewModelOf(::LocationMapViewModel)
    viewModelOf(::LocationEditViewModel)
}
