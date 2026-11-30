# language: es
@android @login @allure-demo
  @allure.label.epic:TiendaMovil
  @allure.label.feature:InicioDeSesion
  @allure.label.severity:normal
Característica: Inicio de sesión
  Como usuario de la tienda
  Quiero ingresar con mis credenciales
  Para acceder al catálogo con mi sesión iniciada

  Antecedentes:
    Dado que estoy en la pantalla de login

  @smoke @login-valido
  @allure.label.story:AccederAlCatalogo
  @allure.label.severity:critical
  Escenario: Ingresar con credenciales válidas
    Cuando ingreso el usuario "bob@example.com"
    Y ingreso la contraseña "10203040"
    Y envío el formulario de login
    Entonces veo el titulo "Products"

  @login-sin-password
  Escenario: Validar que la contraseña es obligatoria
    Cuando ingreso el usuario "bob@example.com"
    Y envío el formulario de login
    Entonces permanezco en la pantalla de login
    Y veo el error de contraseña "Enter Password"

  @login-sin-usuario
  Escenario: Validar que el usuario es obligatorio
    Cuando ingreso la contraseña "10203040"
    Y envío el formulario de login
    Entonces permanezco en la pantalla de login
    Y veo el error de usuario "Username is required"