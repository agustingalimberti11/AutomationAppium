# language: es
@android @login
Característica: Detalle de producto
  Como usuario de la tienda
  Quiero consultar el nombre y el precio de un producto
  Para decidir si lo agrego al carrito

 @smoke
  Escenario: Consultar el detalle de BackPack
  Dado que estoy en el catalogo
  Cuando abro el producto "Sauce Labs Backpack"
  Entonces el detalle muestra el producto "Sauce Labs Backpack"
  Y el precio del producto contiene "$29.99"
