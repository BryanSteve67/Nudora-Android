package com.bosch.finanzas.ui.theme

import androidx.compose.ui.graphics.Color

// ----- Paleta base (tríada de la rueda cromática de Adobe) -----
val Azul = Color(0xFF637CA8)
val Verde = Color(0xFF95A863)
val Terracota = Color(0xFFA86D63)
val GrisOliva = Color(0xFF505349)
val MarronOscuro = Color(0xFF332624)
val AzulOscuro = Color(0xFF242A33)

// =====================================================================
// MODO CLARO: tonos derivados
// =====================================================================

// Texto de importes sobre fondo claro (más oscuros que Verde y Terracota, para que se lean bien)
val VerdeTexto = Color(0xFF5F7040)
val TerracotaTexto = Color(0xFF8F4E43)

// Fondos y superficies claras (blanco cálido y grises suaves)
val Fondo = Color(0xFFF8F7F3)
val SuperficieMasClara = Color(0xFFFFFFFF)
val SuperficieClara = Color(0xFFF3F2EC)
val SuperficieMedia = Color(0xFFEEEDE6)
val SuperficieAlta = Color(0xFFE8E7E0)
val SuperficieMuyAlta = Color(0xFFE2E1DA)
val SuperficieAtenuada = Color(0xFFD9D8D1)
val SuperficieVariante = Color(0xFFE4E3DB)
val Contorno = Color(0xFF7A7D72)
val ContornoSuave = Color(0xFFC9CABF)

// Contenedores: tintes suaves de cada color de la paleta
val AzulContenedor = Color(0xFFDCE3F0)
val VerdeContenedor = Color(0xFFE1E8CF)
val TerracotaContenedor = Color(0xFFF1DEDA)

// Errores: rojo estándar, distinto de la terracota de los gastos
val Error = Color(0xFFBA1A1A)
val ErrorContenedor = Color(0xFFFFDAD6)
val SobreErrorContenedor = Color(0xFF410002)

// =====================================================================
// MODO OSCURO: tonos derivados
// =====================================================================

// Texto sobre fondo oscuro
val TextoSobreOscuro = Color(0xFFE6E4DE)
val TextoSecundarioOscuro = Color(0xFFC2C4B8)

// Superficies: pasos cada vez más claros que el fondo (AzulOscuro)
val SuperficieOscuraMasBaja = Color(0xFF1E232B)
val SuperficieOscuraBaja = Color(0xFF2A3039)
val SuperficieOscuraMedia = Color(0xFF2F3641)
val SuperficieOscuraAlta = Color(0xFF353D49)
val SuperficieOscuraMuyAlta = Color(0xFF3B4450)
val SuperficieOscuraBrillante = Color(0xFF3F4854)
val ContornoOscuro = Color(0xFF8A8D80)

// Acentos aclarados: sobre fondo oscuro, los acentos tienen que ser más claros
val AzulClaro = Color(0xFF9FB6E0)
val VerdeClaro = Color(0xFFB3C47F)
val TerracotaClara = Color(0xFFE8B3AA)
val TerracotaBarraOscura = Color(0xFFC98B80)
val VerdeContenedorOscuro = Color(0xFF44502B)
val SobreVerdeContenedorOscuro = Color(0xFFDDE9BC)

// Errores en oscuro
val ErrorOscuro = Color(0xFFFFB4AB)
val SobreErrorOscuro = Color(0xFF690005)
val ErrorContenedorOscuro = Color(0xFF93000A)
val SobreErrorContenedorOscuro = Color(0xFFFFDAD6)