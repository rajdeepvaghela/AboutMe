package com.rdapps.aboutme.di

import org.koin.core.module.Module

// Platform-specific module that provides KStore<Preferences>
expect val preferencesModule: Module
