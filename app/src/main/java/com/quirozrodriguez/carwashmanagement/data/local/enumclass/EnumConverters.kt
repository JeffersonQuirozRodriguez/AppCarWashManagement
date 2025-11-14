package com.quirozrodriguez.carwashmanagement.data.local.enumclass

import androidx.room.TypeConverter
//Room no guarda enums directamente, así que debes crear un TypeConverter:
class EnumConverters {

    @TypeConverter
    fun fromTipoVehiculo(value: TipoVehiculo?): String? = value?.name

    @TypeConverter
    fun toTipoVehiculo(value: String?): TipoVehiculo? =
        value?.let { TipoVehiculo.valueOf(it) }

    @TypeConverter
    fun fromEstadoCita(value: EstadoCita?): String? = value?.name

    @TypeConverter
    fun toEstadoCita(value: String?): EstadoCita? =
        value?.let { EstadoCita.valueOf(it) }

    @TypeConverter
    fun fromTipoServicio(value: TipoServicio?): String? = value?.name

    @TypeConverter
    fun toTipoServicio(value: String?): TipoServicio? =
        value?.let { TipoServicio.valueOf(it) }

    // === UnidadMedida === ✅ NUEVO
    @TypeConverter
    fun fromUnidadMedida(value: UnidadMedida?): String? = value?.name

    @TypeConverter
    fun toUnidadMedida(value: String?): UnidadMedida? =
        value?.let { UnidadMedida.valueOf(it) }

    // === RolUsuario === ✅ NUEVO
    @TypeConverter
    fun fromRolUsuario(value: RolUsuario?): String? = value?.name

    @TypeConverter
    fun toRolUsuario(value: String?): RolUsuario? =
        value?.let { RolUsuario.valueOf(it) }
}