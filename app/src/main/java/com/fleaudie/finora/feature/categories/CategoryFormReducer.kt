package com.fleaudie.finora.feature.categories

internal fun CategoryFormState.reduce(event: CategoryFormEvent): CategoryFormState =
    when (event) {
        is CategoryFormEvent.NameChanged ->
            copy(name = event.name)

        is CategoryFormEvent.TypeChanged ->
            if (originalCategory == null) {
                copy(type = event.type)
            } else {
                this
            }

        is CategoryFormEvent.IconChanged ->
            copy(icon = event.icon)

        is CategoryFormEvent.ColorChanged ->
            copy(color = event.color)
    }.copy(hasValidationError = false)
