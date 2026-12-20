# Smart Hospital Management System – Design Report

## System Structure
| Package | Description |
| --- | --- |
| GUI | Controllers for every page (one per FXML view), the service interfaces with their implementations and proxies, and the form mediators |
| GUI.util | Holds `SceneNavigator`, the single entry point for switching between pages |
| modules | The business objects of the hospital: patients, doctors, appointments, queue entries, prescriptions, invoices, users, roles and the session, plus their state and billing classes |
| FileUtil | Converts between the text files in `Data/` and the objects in `modules` (one read adapter and one write adapter per entity) |
| exception | `LoginAuthenticationException` for failed logins and `UnauthorizedAccessException` for actions the logged-in role is not allowed to perform |
| programming_2_final_project | `Launcher`, which creates the `Session` and opens the login page |



# User Roles and Permissions
Each user has one of 5 roles and each role holds a fixed set of permissions (created in `Role.byName()`). Before any action the service proxy asks the session whether the logged-in user's role has the required permission, and if it does not an `UnauthorizedAccessException` is thrown
| Role | Permissions |
|---|---|
| Admin | MANAGE_USERS, MANAGE_DEPARTMENTS, MANAGE_DOCTORS, MANAGE_STAFF, MANAGE_PERMISSIONS, MANAGE_CONFIGURATIONS, MANAGE_REPORTS |
| Receptionist | REGISTER_PATIENTS, UPDATE_PATIENTS, MANAGE_APPOINTMENTS, MANAGE_QUEUE, VIEW_PATIENTS |
| Doctor | VIEW_SCHEDULES, VIEW_MEDICAL_HISTORY, EXAMINE_PATIENTS, RECORD_DIAGNOSES, RECORD_NOTES, REQUEST_TESTS, PRESCRIBE_MEDICINE, COMPLETE_CONSULTATIONS |
| Pharmacist | REVIEW_PRESCRIPTIONS, CHECK_STOCK, DISPENSE_MEDICATION, MANAGE_INVENTORY, RECORD_DISPENSING |
| Accountant | GENERATE_INVOICES, RECORD_PAYMENTS, MANAGE_UNPAID_BALANCES, VIEW_BILLING_REPORTS |

*Note: Roles do not share permissions, so for example only the Receptionist can register patients or manage the queue and only the Accountant can generate invoices or record payments*



# Design Patterns
The system uses 8 design patterns. The table below summarizes them and the sections after it explain what drove each one
| Pattern | Type | Main Classes | Used For |
|---|---|---|---|
| Builder | Creational | `PatientBuilder` | Creating patients with many fields |
| Adapter | Structural | `ReaderAdapter`, `WriterAdapter`, `XAdapter`, `XWriteAdapter` | Turning text file rows into objects and back |
| Facade | Structural | `SceneNavigator` | Switching between pages with one call |
| Proxy (Protection) | Structural | `XServiceProxy` | Checking role permissions and logging every action |
| Composite | Structural | `BillItem`, `Invoice`, `ConsultationCharge`, `MedicationCharge`, `AdditionalCharge` | Treating a whole invoice and a single charge the same way |
| Decorator | Structural | `BillDecorator`, `DiscountDecorator`, `TaxDecorator` | Adding discount and tax on top of an invoice total |
| State | Behavioral | `AppointmentState` (6 states), `InvoiceState` (3 states) | Controlling which actions are allowed in each status |
| Mediator | Behavioral | `AppointmentFormMediator`, `ConsultationFormMediator` | Coordinating form controls that depend on each other |

*Note: X stands for the entity or feature name, e.g. `PatientAdapter`, `PatientWriteAdapter`, `PatientServiceProxy`*

-------------------------------------------------------------------------------------
`Builder`: A patient has 7 fields (ID, name, phone, age, address, emergency contact and status) and the receptionist does not always fill them in the same order. A constructor with 7 parameters is hard to read and easy to get wrong (e.g. swapping phone and emergency contact since both are strings), so `PatientBuilder` sets each field by name and creates the `Patient` at the end with `build()`
```java
Patient p = new PatientBuilder().setID(id).setName(name).setPhone(phone)
        .setAge(age).setAddress(address).setEmergencyContact(contact).build();
```

`Adapter`: `Reader.read(file)` and `Writer.write(info, file)` only understand rows of text (a list of maps from column name to value), while the services work with typed objects such as `Patient` or `Invoice`. Instead of changing the reader and writer or converting inside every service, each entity has a read adapter (`getEntities(path)` returns a list of objects) and a write adapter (`writeEntities(list, path)` turns objects back into rows). `Reader` and `Writer` are the adaptees, and `ReaderAdapter<T>` / `WriterAdapter<T>` are the targets the services depend on

`Facade`: Switching to a page takes several steps: load the FXML file, create the scene, set it on the stage, show it and get the controller. Every sidebar button on every page needs this, so `SceneNavigator.switchTo(stage, "Billing")` hides all of it behind one call and returns the page's controller, which then receives the session with `init(session)`

`Proxy`: The system has 5 roles (Admin, Receptionist, Doctor, Pharmacist, Accountant) and each one may only perform certain actions. Putting permission checks inside the controllers or inside the business logic would repeat them everywhere and mix security with logic. Every service therefore has a proxy that implements the same interface as the real implementation, so controllers do not notice the difference. The proxy asks the session for the permission first, forwards the call to the real service and then records the action in the session log
```java
public void add(Patient p) {
    require(Permissions.REGISTER_PATIENTS);   // session.can(...) throws UnauthorizedAccessException
    real.add(p);
    session.log("registered patient " + p.getName());
}
```

`Composite`: An invoice is made of different kinds of charges: the consultation fee, one charge per dispensed medicine and any extra charges the accountant adds. All of them implement `BillItem` (`getTotal()` and `describe()`), and `Invoice` itself is also a `BillItem` that holds a list of items and sums their totals. This way the invoice does not need to know which kind of charge it holds

`Decorator`: Discount and tax are optional and can be combined. Creating a subclass for every combination (discounted invoice, taxed invoice, discounted and taxed invoice) does not scale, so `DiscountDecorator` and `TaxDecorator` wrap any `BillItem` and change its total. The invoice wraps itself only with what applies, so the discount is taken first and the tax is added on the discounted amount
```java
public BillItem finalBill() {
    BillItem bill = this;
    if (discountPercent > 0) bill = new DiscountDecorator(bill, discountPercent);
    if (taxPercent > 0)      bill = new TaxDecorator(bill, taxPercent);
    return bill;              // getFinalTotal() returns finalBill().getTotal()
}
```

`State`: Appointments and invoices move through a fixed set of statuses and each status allows different actions. Without the pattern every method would need a large if/switch on the status. Instead each status is a class that decides what happens and which state comes next, and any action that is not allowed in the current state throws an `IllegalStateException`

| Object | States | Allowed transitions |
|---|---|---|
| Appointment | Booked, CheckedIn, InProgress, Completed, Cancelled, NoShow | Booked → CheckedIn / Cancelled / NoShow, CheckedIn → InProgress / NoShow, InProgress → Completed |
| Invoice | Unpaid, PartiallyPaid, Paid | Unpaid / PartiallyPaid → PartiallyPaid or Paid depending on the remaining balance, Paid rejects any further payment |

`Mediator`: The booking and consultation forms have controls that depend on each other. For example choosing a doctor enables the date picker, choosing a date loads the doctor's free time slots, and the Book button is only enabled once everything is selected. If every control updated the others directly they would all be tied to each other, so each control only notifies the mediator (`patientChanged()`, `doctorChanged()`, `dateChanged()`, `slotChanged()`) and the mediator decides what to enable, clear or reload

*Note: JavaFX listeners (`addListener`) follow the Observer pattern, but they are built into JavaFX so they are not counted as one of the system's patterns. The `Session` is created once in `Launcher` and passed to every page, it is not a Singleton*



# System Communication
The system follows a layered structure where each layer only talks to the layer below it
**View → Controller → Service Proxy → Service Implementation → Business Objects → File Adapters → Text Files**
| From | To | Why | Example |
|---|---|---|---|
| FXML view | Controller | A button press or a selection calls the controller's handler | Pay button → `payInvoice()` |
| Controller | SceneNavigator | To switch to another page and hand it the session | `SceneNavigator.switchTo(stage, "Billing")` then `init(session)` |
| Controller | Mediator | When a form control changes | `mediator.dateChanged()` |
| Controller / Mediator | Service Proxy | Every action and every lookup goes through the proxy | `billingService.pay(invoice, cash)` |
| Service Proxy | Session | To check the permission before the action and log it after | `session.can(RECORD_PAYMENTS)`, `session.log(...)` |
| Service Proxy | Service Implementation | To perform the actual work once allowed | `real.pay(invoice, cash)` |
| Service Implementation | Another Service Implementation | When one feature changes another feature's data | Queue check-in calls `appointments.checkIn(a)` |
| Service Implementation | Business Objects | To apply the rules of the hospital | `invoice.pay(cash)` |
| Business Object | State Object | To let the current state decide the outcome | `state.pay(this, cash)` |
| Service Implementation | Write / Read Adapter | To save after every change and to load at startup | `new InvoiceWriteAdapter().writeEntities(invoices, FILE)` |
| Adapter | Writer / Reader | To write or read the rows of the text file | `Writer.write(info, file)` |

Errors travel back up the same path: the proxy throws `UnauthorizedAccessException` when the role is not allowed, the services and states throw `IllegalArgumentException` or `IllegalStateException` when a rule is broken, and the controller catches them and shows the message on the page

## Example: Recording a Payment
1. The accountant selects an invoice, enters the cash amount and presses Pay, so `BillingController.payInvoice()` runs
2. The controller calls `billingService.pay(invoice, cash)` on the `BillingServiceProxy`
3. The proxy calls `session.can(RECORD_PAYMENTS)`. If the logged-in role does not have it an `UnauthorizedAccessException` is thrown and nothing else happens
4. The proxy forwards the call to `BillingServiceImplementation.pay(invoice, cash)`
5. The implementation calls `invoice.pay(cash)` and the invoice passes it to its current state with `state.pay(this, cash)`
6. `UnpaidState` calls `invoice.takePayment(cash)`, which takes at most the remaining balance, then moves the invoice to `PaidState` or `PartiallyPaidState` with `setState(...)`
7. The implementation saves all invoices with `InvoiceWriteAdapter.writeEntities(...)`, which converts them to rows and calls `Writer.write(info, file)`
8. The proxy records the payment with `session.log(...)`, so it appears on the Reports page
9. The amount taken is returned to the controller, which refreshes the table and shows the change or the remaining balance

*The other workflows (registering a patient, booking, check-in, consultation, dispensing) follow the same path with their own controller, proxy and service. They are shown in full in the sequence and communication diagrams*
