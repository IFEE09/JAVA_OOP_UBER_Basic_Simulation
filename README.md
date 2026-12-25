# Simulación de Uber en Java

Simulación en consola de una app de viajes, hecha para practicar **programación orientada a objetos**: herencia, clases abstractas, polimorfismo, encapsulamiento y composición. **Java 21**, Maven y JUnit, sin otras dependencias.

```
$ java -jar target/uber-simulation.jar 5 2
#1 Diego Uc pidió UberPool para 1: Paseo de Montejo → Altabrisa, 6.8 km
   Lo lleva Elena Ku en Chevrolet Aveo (YUC-201)
#2 Ana Pech pidió UberSUV para 3: Paseo de Montejo → Parque de las Américas, 1.6 km
   Lo lleva Paty Dzul en Chevrolet Suburban (YUC-401)
—  Sofía Tun pidió UberPool para 1: no hay auto libre
#3 Sofía Tun pidió UberBlack para 3: Gran Museo del Mundo Maya → Paseo de Montejo, 7.8 km
   Lo lleva Jorge May en Audi A4 (YUC-301)
#1 terminado: $54.60 con Tarjeta •••• 4242
#4 Ana Pech pidió UberX para 3: Parque de las Américas → Paseo de Montejo, 1.6 km
   Lo lleva Rosa Canul en Nissan Versa (YUC-101)
#2 terminado: $110.00 con Efectivo
   Sofía Tun: Saldo insuficiente en PayPal. Paga en efectivo
#3 terminado: $191.96 con Efectivo
#4 terminado: $35.00 con Efectivo

Viajes terminados: 4 · Sin auto: 1 · Total cobrado: $391.56
Ganancias por conductor (75 %):
  Rosa Canul  UberX     $26.25
  Luis Chan   UberX     $0.00
  Elena Ku    UberPool  $40.95
  Jorge May   UberBlack $143.97
  Paty Dzul   UberSUV   $82.50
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
