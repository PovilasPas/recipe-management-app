package com.povilaspas.recipemanagementapp.utils.data

sealed interface EncryptionError {
    data object InvalidIvLength : EncryptionError
    data object InvalidEncryptedData : EncryptionError
    data object MissingKey : EncryptionError
}