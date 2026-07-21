package com.utn.utncoin.model;

public enum TipoTransaccion {
    REGISTRO_INICIAL,   // HU1: 10 UTNGolCoins al registrarse
    BONO_DIARIO,        // HU2: 1 UTNGolCoin al iniciar sesión
    APUESTA,            // HU13: descuento por predicción realizada
    PREMIO              // HU14: acreditación por predicción acertada
}
