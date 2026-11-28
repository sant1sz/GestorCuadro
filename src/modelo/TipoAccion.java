package modelo;

/**
 * Los tipos de acción que se pueden deshacer.
 * Cada Accion guardada en la pila del historial tiene uno de estos tipos,
 * y según el tipo Sistema sabe cómo deshacerla.
 */
public enum TipoAccion {
    REGISTRAR_TRABAJO,
    ELIMINAR_TRABAJO,
    MODIFICAR_TRABAJO,
    AGREGAR_MES,
    ELIMINAR_MES,
    AGREGAR_PUBLICIDAD
}
