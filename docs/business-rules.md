# Business Rules

## Products
- Solo el rol ADMIN puede crear, editar o eliminar productos(soft delete).
- El nombre, categoría y precio son obligatorios.
- El precio no puede ser 0, negativo o nulo.
- Los productos no se eliminan físicamente, se dan de baja (soft delete).

## Users
- El username es único y queda reservado aunque el usuario esté dado de baja.
- La contraseña tiene al menos 8 caracteres y se guarda con hash BCrypt.
- Nadie puede editar ni dar de baja su propia cuenta desde /v1/users/{id}.
- Un usuario dado de baja no puede iniciar sesión ni usar tokens ya emitidos.

## Sales
- La venta se asocia al usuario autenticado; el cliente no envía el usuario.
- El talle (productSize) es obligatorio en cada item.
- priceAtMoment es opcional, pero si se envía debe ser mayor a 0.
- No se pueden vender productos dados de baja.
- Solo las ventas COMPLETED se pueden editar o cancelar.
- Una venta cancelada no se puede reactivar en esta versión.
- El reporte diario suma solo ventas COMPLETED.

## Sale Status
- **COMPLETED:** la venta fue registrada exitosamente y es válida.
- **CANCELED:** la venta fue anulada. Queda registrada en el sistema pero no es válida.
  Solo el rol ADMIN o EMPLOYEE pueden cancelar una venta.