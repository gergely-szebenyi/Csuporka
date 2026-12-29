package com.prekogdevs.csuporka.backend.common.json

import com.prekogdevs.csuporka.contract.json.InstantSerializer
import com.prekogdevs.csuporka.contract.json.LocalDateSerializer
import com.prekogdevs.csuporka.contract.json.LocalTimeSerializer
import com.prekogdevs.csuporka.contract.json.UuidSerializer
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.springframework.boot.http.converter.autoconfigure.ServerHttpMessageConvertersCustomizer
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.converter.json.KotlinSerializationJsonHttpMessageConverter
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.JacksonModule
import tools.jackson.databind.MapperFeature
import tools.jackson.databind.cfg.CoercionAction
import tools.jackson.databind.cfg.CoercionInputShape
import tools.jackson.databind.cfg.MapperConfig
import tools.jackson.databind.introspect.AnnotatedMember
import tools.jackson.databind.introspect.AnnotatedParameter
import tools.jackson.databind.introspect.NopAnnotationIntrospector
import tools.jackson.databind.module.SimpleModule
import tools.jackson.databind.type.LogicalType
import tools.jackson.module.kotlin.KotlinFeature
import tools.jackson.module.kotlin.KotlinModule

/**
 * The backend's JSON settings: the same formats as the contract's serializer
 * (`specs/contract/api-conventions`), and strict reading so that every unreadable value ends as
 * 400 `MALFORMED_REQUEST` (`specs/contract/api-errors`, "Malformed requests").
 */
@Configuration(proxyBeanMethods = false)
class JacksonConfig {

    /** Reads and writes the contract's scalar types with the contract's own serializers. */
    @Bean
    fun contractTypesModule(): JacksonModule = SimpleModule("ContractTypes").apply {
        bridge(Uuid::class.java, UuidSerializer)
        bridge(Instant::class.java, InstantSerializer)
        bridge(LocalDate::class.java, LocalDateSerializer)
        bridge(LocalTime::class.java, LocalTimeSerializer)
    }

    @Bean
    fun strictJsonCustomizer(): JsonMapperBuilderCustomizer = JsonMapperBuilderCustomizer { builder ->
        builder.disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
        builder.disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
        builder.enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
        builder.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        builder.withCoercionConfig(LogicalType.Textual) { config ->
            config.setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
            config.setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
            config.setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail)
        }
        // Registered after Spring Boot's modules, so this Kotlin module replaces the default one.
        builder.addModule(
            KotlinModule.Builder()
                .enable(KotlinFeature.StrictNullChecks)
                .build(),
        )
    }

    /**
     * Marks every constructor parameter as required, so a missing field fails even when it is
     * nullable: a documented field is always present (`api-conventions`). The Kotlin module would
     * otherwise read a missing nullable field as `null`. A parameter with a default value stays
     * optional.
     */
    @Bean
    fun requiredFieldsModule(): JacksonModule = object : SimpleModule("RequiredFields") {
        override fun setupModule(context: SetupContext) {
            super.setupModule(context)
            context.insertAnnotationIntrospector(RequiredCreatorParameters)
        }
    }

    /**
     * Leaves Jackson as the only JSON reader and writer. Spring would otherwise handle the
     * contract's `@Serializable` types with its own kotlinx.serialization converter, which knows
     * none of the settings above and rejects unknown fields.
     */
    @Bean
    fun jacksonOnlyCustomizer(): ServerHttpMessageConvertersCustomizer = ServerHttpMessageConvertersCustomizer { builder ->
        builder.configureMessageConvertersList { converters ->
            converters.removeIf { it is KotlinSerializationJsonHttpMessageConverter }
        }
    }

    private object RequiredCreatorParameters : NopAnnotationIntrospector() {
        override fun hasRequiredMarker(config: MapperConfig<*>, m: AnnotatedMember): Boolean? =
            if (m is AnnotatedParameter) true else null
    }

    private fun <T : Any> SimpleModule.bridge(type: Class<T>, serializer: kotlinx.serialization.KSerializer<T>) {
        addSerializer(type, ContractValueSerializer(type, serializer))
        addDeserializer(type, ContractValueDeserializer(type, serializer))
    }
}
