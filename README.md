# Simulación de Uber en Java

Simulación en consola de una app de viajes, hecha para practicar **programación orientada a objetos**: herencia, clases abstractas, polimorfismo, encapsulamiento y composición. **Java 21**, Maven y JUnit, sin otras dependencias.

```
$ java -jar target/uber-simulation.jar 6 3
SALIDA
```

## Qué simula

- **Asignación:** cada solicitud la toma el auto libre más cercano del servicio pedido, si caben los pasajeros.
- **Tarifas:** banderazo + kilómetros + minutos, con cobro mínimo. Cada servicio tiene la suya.
- **Viajes con estados:** solicitado → en curso → terminado, o solicitado → cancelado. No se puede saltar ninguno.
- **Pagos:** efectivo, tarjeta (número validado con el algoritmo de Luhn, vencimiento y crédito) y PayPal con saldo. Si un pago se rechaza, el viaje sigue abierto hasta que se pague de otra forma.
- **Ganancias:** quien conduce recibe el 75 % y su auto queda libre en el destino.

## Correrla

Requiere Java 21 o mayor. Maven se descarga solo con el wrapper.

```bash
git clone https://github.com/IFEE09/JAVA_OOP_UBER_Basic_Simulation.git
cd JAVA_OOP_UBER_Basic_Simulation
./mvnw package                                 # compila y corre las pruebas
java -jar target/uber-simulation.jar           # 8 solicitudes al azar
java -jar target/uber-simulation.jar 20 7      # 20 solicitudes, semilla 7 (resultado repetible)
```

## Diseño

```mermaid
classDiagram
    direction TB
    class Account { <<abstract>> }
    class Car {
        <<abstract>>
        +getService() ServiceType
        +getCapacity() int
        +canTake(passengers) boolean
    }
    class UberNormal { <<abstract>> }
    class UberLuxury { <<abstract>> }
    class Payment {
        <<abstract>>
        +pay(amount)
        #charge(amount)
    }
    class Trip {
        +start()
        +complete()
        +cancel()
    }
    Account <|-- User
    Account <|-- Driver
    Car <|-- UberNormal
    Car <|-- UberLuxury
    UberNormal <|-- UberX
    UberNormal <|-- UberPool
    UberLuxury <|-- UberBlack
    UberLuxury <|-- UberSUV
    Payment <|-- Cash
    Payment <|-- Card
    Payment <|-- Paypal
    User --> Payment : paga con
    Car --> Driver : lo conduce
    Trip --> User
    Trip --> Car
    Trip --> Route
    Dispatcher --> Car : flota
    Dispatcher ..> Trip : crea
```

| Concepto | Dónde verlo |
|---|---|
| Clases abstractas y herencia | `Car` → `UberNormal` / `UberLuxury` → servicios concretos |
| Polimorfismo | `Payment.pay()` valida el importe y cada método de pago decide cómo cobrar |
| Encapsulamiento | Los objetos se validan al crearse y solo cambian con métodos que respetan sus reglas |
| Composición | Un `Trip` reúne usuario, auto y ruta |
| Records y enums | `Route`, `Location`, `Fare`; `ServiceType`, `TripStatus` |
| Inyección de dependencias | `Simulation` recibe el azar, el reloj y la salida, y por eso se puede probar |

El proyecto parte de este [diagrama UML](docs/uml-original.png), de noviembre de 2021.

## Estructura

```
src/main/java/uber/
  Main.java, Simulation.java   Consola y escenario en Mérida, Yucatán
  account/                     Cuentas: User y Driver
  car/                         Autos, servicios y tarifas
  payment/                     Métodos de pago
  trip/                        Ubicaciones, rutas, viajes y asignación
src/test/java/uber/            Pruebas con JUnit 5
```
