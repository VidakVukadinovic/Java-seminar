# Restaurant Order Management System (Java, client–server)

A desktop system for managing restaurant orders, waiters, menu items and tables, built for the Software Design course at the Faculty of Organizational Sciences, University of Belgrade. The code and UI are in Serbian; this README explains the structure in English.

## The product view

| | |
|---|---|
| **User** | Waiters and restaurant managers during busy service |
| **Problem** | Orders written on paper and re-typed lead to mistakes, slow billing and no overview of what is open |
| **Solution** | One shared system: waiters create and update orders at the table, managers keep the menu, staff and shifts up to date |

## What it does

- Waiters log in and create orders (*narudžbenice*) with line items for a guest and table
- Orders are tracked through their lifecycle and confirmed as paid
- Admin screens manage the menu (*jelovnik*), waiters (*konobari*) and their shifts
- The server has its own window to configure the database and port, and to start or stop the server

## Architecture

Three NetBeans projects:

| Project | Role |
|---|---|
| `Seminarski_Klijent` | Swing client: forms (`Forme/`), controllers (`Controller/`), socket communication (`Komunikacija/`) |
| `Seminarski_Server` | Multithreaded socket server: one thread per client, 20 system operations (`Operacije/`), database broker (`repozitorijum_baza*/`) |
| `Seminarski_Zajednicki` | Shared code: domain model (`Model/`) and the request/response protocol (`KomunikacijaZ/`) |

```
Swing client ──Request/Response objects over TCP sockets──► Server (thread per client)
                                                             └── system operation ──► DB broker ──► MySQL
```

### Design choices

- **Template Method for system operations.** Every operation extends `ApstraktnaGenerickaOperacija`, which checks preconditions and runs the operation inside a database transaction (commit or rollback). New operations only implement `preduslovi` (preconditions) and `izvrsiOperaciju` (the operation itself).
- **Generic database broker.** Domain objects extend `ApstraktniDomenskiObjekat`, so one broker handles insert, update, delete and search for all entities.
- **Layered design** following Larman's method: UI → controller → communication → system operations → broker → database.

## Tech

Java (Swing, sockets, multithreading), MySQL (JDBC), NetBeans (Ant).

## Running

1. Create the MySQL database and set its connection in `Seminarski_Server/config.properties` (or through the server's configuration window).
2. Open the three projects in NetBeans, build `Seminarski_Zajednicki` first.
3. Run `Seminarski_Server`, start the server, then run `Seminarski_Klijent`.
