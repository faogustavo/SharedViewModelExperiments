package org.example.project.api.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

typealias ListAllBreedsResponse = BaseResponse<Map<String, List<String>>>

@Serializable
data class BaseResponse<T>(
    val message: T,
    val status: Status,
) {
    val isSuccess: Boolean
        get() = status == Status.Success
}

@Serializable
enum class Status {
    @SerialName("success")
    Success,

    @SerialName("error")
    Error,
}
