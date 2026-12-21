# Nazm - To-Do List Application

A desktop to-do list written in Java with Swing, made for the Selected Labs in Software Engineering course project. On screen the app is called Nazm (نظّم, "organise"); the project itself is the To-Do List Application the brief asked for.

It is a single-user program: you open it, add your tasks, tick them off, and the list is still there the next time you start it. The code is built around five design patterns (Singleton, Factory Method, Observer, Prototype and Decorator), and most of it exists to show those patterns doing real work rather than sitting on a slide.

![The task list](screenshots/list-page.png)

## What the app does

- Tasks of three types: simple, urgent (to be finished within a number of hours) and recurring (comes back every N days).
- Each task has a title, a note, a priority (low, medium, high), a due date picked from a small calendar, and a colour.
- Three statuses in a loop: Pending, In Progress, Completed, and back to Pending. A card can be ticked done, or its status pill clicked.
- A recurring task that is completed immediately produces its next occurrence, with the date moved forward and the status back to Pending.
- Star important tasks, and filter the list with the chips: All, Pending, In progress, Completed, Starred.
- Search in titles, notes and task types; sort by priority or by due date.
- The same list as cards or as a seven column table.
- Four counters and a progress bar at the top of the list.
- A profile page with the name the program calls you by, and the counts of your list.
- Everything is saved after every change, so nothing is lost when the program closes.

The interface is painted by the program itself (rounded cards, chips, pills, the scroll bar, the calendar popup), so it does not depend on the look and feel of the machine it runs on.

![The form, with the calendar open](screenshots/form-page.png)

## Built with

- Java 8 (the project is set to source and target 1.8).
- Swing for the interface, with no external library: everything used is in the JDK.
- A NetBeans Ant project: `build.xml`, `nbproject/` and `manifest.mf`.

## How to run it

You need Java 8 or newer and NetBeans.

1. Open NetBeans and choose File > Open Project.
2. Pick the folder that holds `build.xml` (the root of this repository).
3. Press Run (F6). The main class is `todolist.Main`.

Without NetBeans the JDK is enough:

```
javac -d build/classes $(find src -name "*.java")
java -cp "build/classes:src" todolist.Main
```

On Windows the class path separator is `;`. `src` is on the class path because the two images (`logo.png` and `header.png`) are read from their package folder.

The first run shows nine example tasks so that every feature has something to show. They behave like any other task, so you can delete them.

## How the code is organised

Four packages, and the calls only go one way: the pages ask the manager, the manager holds the tasks, and nothing in the model knows that a window exists.

```
src/todolist
  Main.java
  model/   Task, SimpleTask, UrgentTask, RecurringTask, TaskType, TaskPriority, TaskStatus
  core/    ToDoManager, TaskFactory, TaskObserver, TaskEvent, NotificationService,
           TaskStore, FileTaskStore, BackupTaskStore, TaskLine
  ui/      MainFrame, OpeningPage, ListPage, TaskCard, TaskTable, TaskDetailsPage,
           TaskFormPage, ProfilePage, Theme, logo.png, header.png
```

### todolist.model

- `Task` - the abstract base of every task: title, note, priority, due date, star, colour, creation date and status. It declares `getType()`, `getTypeDetails()`, `getExtraValue()` and `clone()`, keeps the status workflow in `advanceStatus()`, and has the small derived helpers the cards use, such as `getDueLabel()` and `isOverdue()`.
- `SimpleTask` - an ordinary task with nothing extra; `getExtraValue()` returns 0.
- `UrgentTask` - adds `deadlineHours`, the window the task has to be finished in.
- `RecurringTask` - adds `repeatEveryDays` and `createNextOccurrence()`, which clones the task and moves its date forward.
- `TaskType` - SIMPLE, URGENT, RECURRING, with the label the combo box shows.
- `TaskPriority` - LOW, MEDIUM, HIGH, each with a label, a colour and the weight the sort order uses.
- `TaskStatus` - PENDING, IN_PROGRESS, COMPLETED, each with a label, the two colours of the status pill, a hint sentence, and `next()` for the workflow.

### todolist.core

- `ToDoManager` - the one task list (Singleton) and the subject of the Observer pattern. Holds the tasks, the observers and the user's name; adds, updates and deletes tasks; moves a task through its statuses; filters and sorts for the pages; saves and loads through `TaskStore`; builds the example list on a first run.
- `TaskFactory` - Factory Method: `create(type, title, note, priority, dueDate, extra)` returns the right concrete task, with the default hours or days of that type filled in.
- `TaskObserver` - the observer interface: one method, `onTasksChanged(TaskEvent)`.
- `TaskEvent` - what happened (ADDED, UPDATED, DELETED, STATUS_CHANGED, RELOADED) and to which task.
- `NotificationService` - the one message strip (a second Singleton) and a second observer: it turns an event into a sentence and passes it to its listeners.
- `TaskStore` - what the program is allowed to do with the saved list: `exists()`, `readLines()`, `write(String)`. No file is mentioned in it.
- `FileTaskStore` - the only class that touches the disk: creates the folder, reads the file, replaces it, and skips a write whose text is already in the file.
- `BackupTaskStore` - Decorator: implements `TaskStore` around another `TaskStore`, copies the file as it was just before every write, and passes `exists()` and `readLines()` straight through.
- `TaskLine` - one saved line read as a task: the columns in order, the defaults for the columns an older file does not have, and the one column that was retired. Plain code, no pattern.

### todolist.ui

- `MainFrame` - the one window: a CardLayout with the five pages and the navigation between them. It also asks the delete confirmation question.
- `OpeningPage` - the first page: the logo, one optional name field, and Start.
- `ListPage` - the list page: counters, progress bar, search field, filter and sort chips, cards or table, and the message strip. It is an observer.
- `TaskCard` - one task as a card, painted by hand, with the tick box, the star, the status pill and the Edit and Delete buttons. It reports clicks through its `Actions` interface and changes nothing itself.
- `TaskTable` - the same tasks as a table: a table model, two renderers, and the same `Actions` object the cards use.
- `TaskDetailsPage` - one task on its own page, with its facts and its four actions. An observer.
- `TaskFormPage` - the form for a new task and for an existing one: the fields, the colour swatches and the painted calendar.
- `ProfilePage` - the avatar, the greeting, the day the list was started, the name field and four counts.
- `Theme` - the look of the program in one class: colours, fonts and the hand-painted components (Card, Button, Chip, Pill, Field, Combo, Avatar, Lockup, scroll bar).
- `logo.png` and `header.png` - the two images, loaded as resources so they travel inside the jar.

## One action, start to finish

Ticking a task on a card touches most of the program, so it is a good way to read the code.

1. The card reports the click to `ListPage`, which calls `ToDoManager.setCompleted(task, true)`.
2. The manager does not set the status itself. It keeps asking the task to advance until the status it wants is reached, so the workflow stays in `TaskStatus.next()`.
3. The manager tells every registered observer, with a `TaskEvent` (Observer). `ListPage` redraws the cards, the counters and the progress bar; `NotificationService` writes a sentence in the message strip.
4. If the task was a recurring one and it is now completed, the manager asks it for its next occurrence. That copy is made with `clone()` and then changed (Prototype), and it is added to the list unless a pending occurrence with the same title and date is already there.
5. The manager saves the list through its `TaskStore`. `BackupTaskStore` keeps the file from before the change as `tasks.tsv.bak` first, and `FileTaskStore` then writes the new text.

## Where the list is saved

One text file, one line per task, in your home folder: `~/.todolist-app/tasks.tsv` (on Windows, `C:\Users\<name>\.todolist-app\tasks.tsv`). The columns are separated by tabs, so the file stays readable in a text editor. The first line holds the name the program greets you with and the day the list was started.

The manager never opens the file itself: it asks the `TaskStore`, and the class behind it is `FileTaskStore`. Before every save, `BackupTaskStore` copies the file as it was to `tasks.tsv.bak` in the same folder, so the version from before the last change is always one file away. Reading a line goes through `TaskLine`, which is also where old files are handled.

## SOLID principles

We went through the five principles on the code we actually wrote. Some of them are only partly met, and this section says where.

### Single Responsibility

Most classes do one job, and the package split is what makes that visible. `FileTaskStore` only touches the disk. `TaskObserver` has a single method. `Theme` only draws. Each page is one screen with its own controls.

Two places are less clean. `ToDoManager` keeps the list, and it also writes the file format itself (`save()` and `load()` build and split the tab separated lines) and builds the example list in `seedDemoTasks()`. The disk is hidden behind `TaskStore`, but the format is not. And `Task` has `getDueLabel()` and `getStatusHint()`, which return English sentences such as "Due in 5 days", while `TaskPriority` and `TaskStatus` hold `java.awt.Color` values. That wording and those colours belong to the interface, not to the model.

### Open/Closed

Two parts are genuinely closed for modification. A new observer can be added without touching `ToDoManager`, because it only knows the `TaskObserver` interface. A different kind of storage can be written behind `TaskStore` without touching the logic of the manager, and so can a store that only adds something to another one: `BackupTaskStore` was written that way, around `FileTaskStore`, and no line of `ToDoManager` had to change for it.

A new kind of task is not as open. It needs a new subclass, a new constant in `TaskType`, a new case in `TaskFactory.create()`, and a branch in `TaskFormPage.updateExtraRow()` so the form knows which extra field to show. A third sort order is similar: a value in `ToDoManager.SortOrder`, a branch in `getTasks()`, and one more comparator method.

### Liskov Substitution

The three task types are used as `Task` everywhere: the manager, the cards, the table, the details page and the form all take a `Task` and do not need to know which one it is. `clone()` returns the right concrete type, `getExtraValue()` returns 0 for a simple task instead of failing, and no subclass tightens what a method accepts or changes what it returns.

The weak spot is that two classes still ask for the type with `instanceof`. `ToDoManager.publishStatusChange()` checks whether the task is a `RecurringTask` before producing the next occurrence, and `TaskFormPage` reads the hours or the interval with `instanceof UrgentTask` and `instanceof RecurringTask`. That works and does not break the contract, but a method on `Task`, for example `setExtraValue(int)`, would keep the substitution pure and remove both checks.

### Interface Segregation

The interfaces are small and each has one reason to exist: `TaskObserver` (one method) and `TaskStore` (three). No class is made to implement a method it does not use, and `BackupTaskStore` passes on all three of `TaskStore` because it is meant to stand in for another one.

The exception is `TaskCard.Actions`, the callback interface a card uses to talk to the list page. It has six methods (`onOpen`, `onAdvance`, `onToggleDone`, `onEdit`, `onDelete`, `onStar`), so a class that wants two of them still has to write all six. Today `ListPage` is the only implementation and it uses all six, so nothing is broken, but it is the one interface we would split.

### Dependency Inversion

The manager depends on the `TaskStore` abstraction rather than on `FileTaskStore` for what it does: the field is declared as `TaskStore` and only `exists()`, `readLines()` and `write()` are called on it. In the same way it notifies `TaskObserver` objects and has no idea that the pages or the message strip exist.

Two things stop it from being fully inverted. The concrete store is created inside the manager's private constructor (`new BackupTaskStore(new FileTaskStore(...), file)`) and the field is final, so there is no way to give the manager another store, for example a fake one in a test. And the pages call `ToDoManager.getInstance()` directly, so the interface layer depends on a concrete class, not on an interface.

### Where the five stand

| Principle | How it stands | Where to look |
| --- | --- | --- |
| Single Responsibility | Mostly | `FileTaskStore`, `TaskObserver` and `Theme` do one job; `ToDoManager` also writes the file format and the example list |
| Open/Closed | Partly | Observer, `TaskStore` and the decorator around it are open; a new task type edits `TaskType`, `TaskFactory` and the form |
| Liskov Substitution | Holds, with two type checks | `Task` is used everywhere; `instanceof` in `ToDoManager.publishStatusChange()` and `TaskFormPage` |
| Interface Segregation | Mostly | `TaskObserver` and `TaskStore` are small; `TaskCard.Actions` has six methods |
| Dependency Inversion | Partly | The manager talks to `TaskStore` but builds the `FileTaskStore` and its decorator itself; the pages use the concrete singleton |

## Design patterns

Five patterns, all from the lab sections. Each one is here because the program needs it.

### Singleton

What it is. A class that makes sure it has exactly one instance, with one static way to reach it.

Why we used it. The task list is shared state. If the list page, the task page and the form each created their own manager, a task added in the form would not exist on the list. There is no way to build a second one, so there is no way to have two lists. `NotificationService` is a singleton for the same reason from the other side: there is one place that produces the messages.

Where it lives. `ToDoManager`: a private constructor, a private static instance, and `public static synchronized getInstance()`. `NotificationService.getInstance()` has the same shape, plus `addListener(Consumer<String>)`.

What you can see. A task added on the form changes the four counters on the list page behind it, because both read the same object.

### Factory Method

What it is. One method decides which concrete class to create, so the caller only has to name the type it wants.

Why we used it. The form knows the user chose "Urgent", but it should not know that there is a class called `UrgentTask`, or that such a task also needs a number of hours. The same decision is needed when the saved file is read back, and both places should fill in the same defaults (24 hours for an urgent task, 7 days for a recurring one).

Where it lives. `TaskFactory.create(TaskType, String, String, TaskPriority, LocalDate, int)`, a static method with one switch over the type; its products are `SimpleTask`, `UrgentTask` and `RecurringTask`. It is called from `TaskFormPage.save()` for a new task and from `TaskLine.read()` when the file is loaded.

What you can see. Choosing "Urgent" in the Type box shows the "Finish within (hours)" field, and the form still never writes `new UrgentTask(...)`.

### Observer

What it is. One subject keeps a list of observers and tells all of them when it changes, without knowing what they are.

Why we used it. The same task is on screen in several places at once: the cards, the counters, the progress bar, the table, the task page and the message strip. Without the pattern each of those would have to refresh the others after every change, and the one that forgot would show a list that is quietly out of date.

Where it lives. `TaskObserver.onTasksChanged(TaskEvent)` is the interface; `ToDoManager.addObserver()` and `ToDoManager.notifyObservers()` are the subject side; `TaskEvent` carries the kind of change and the task. The observers are `ListPage` and `TaskDetailsPage`, which register themselves in their constructors, and `NotificationService`, which is registered in `Main.main`. `NotificationService` passes the sentence to its own listeners, which is how `ListPage.showToast()` receives it.

What you can see. Ticking one card moves the counters, the progress bar and the message strip at once, from a single call.

### Prototype

What it is. A new object made by copying an existing one, instead of building it again field by field.

Why we used it. When a recurring task is completed, its next occurrence has to keep the title, the note, the priority and the colour the user picked, and change only the date and the status. Writing that copy out by hand means remembering every field, and a field added later would silently be lost. A copy carries everything by itself, and the caller gets the right subclass without writing `new`.

Where it lives. `Task.clone()` is abstract; `SimpleTask`, `UrgentTask` and `RecurringTask` each have a private copy constructor and answer `clone()` with a copy of themselves. `RecurringTask.createNextOccurrence()` clones the task and then changes the copy, and `ToDoManager.spawnNextOccurrence()` calls it when a recurring task reaches Completed.

What you can see. Ticking a Recurring task adds a Pending copy with the next date, in the same colour. Ticking the finished task again does not add a second copy, because the manager keeps the set of occurrences that have already produced theirs.

### Decorator

What it is. A class that wraps another object of the same interface, adds one behaviour of its own, and passes every other call straight through to the object it wraps.

Why we used it. The list is saved after every change into one small file, and there is no undo. A write that stopped halfway, or a change the user did not mean, would take the whole list with it. The copy of the previous version has to be made around the save, and the manager should not have to know that it is being made: it saves the list as before, and something between it and the file keeps what was there.

Where it lives. `TaskStore` is the interface and `FileTaskStore` is the real store. `BackupTaskStore` implements the same three methods, holds another `TaskStore`, and in `write(String data)` copies the file to `tasks.tsv.bak` before handing the text to the store it wraps; `exists()` and `readLines()` are passed on unchanged. `ToDoManager` builds `new BackupTaskStore(new FileTaskStore(file), file)` in its constructor, so every other class still talks to a `TaskStore` and nothing else in the program changed.

What you can see. Change anything in the list and `~/.todolist-app/tasks.tsv.bak` holds the version from before that change, while the program on screen looks exactly the same. Putting the list back is copying that file over `tasks.tsv`.

## What we would improve

- Tests. There are none, and every check we did was by hand. Testing `ToDoManager` would first need a way to give it a different `TaskStore`, which today we cannot.
- The two `instanceof` checks (see Liskov above). A `setExtraValue(int)` on `Task` would remove both.
- Give the manager its store from outside instead of building a `FileTaskStore` in the constructor, and let the pages depend on an interface rather than on `ToDoManager.getInstance()`.
- Move the file format out of `ToDoManager`. A writer next to `TaskLine` would leave the manager with list logic only.
- Move the English sentences out of the model (`getDueLabel()`, `getStatusHint()`) into the ui package.
- `ListPage` is about 700 lines and holds the counters, the toolbar, the cards, the table and the message strip. It could be split into a few panels.
- An empty list comes back as the example list on the next start, because the loader treats a file with no tasks as a first run. A "start empty" option would fix that.
- Undo. Deleting a task asks once, and then it is gone.

## Team

Course project for Selected Labs in Software Engineering.

- Shams Mohamed Sayed
- Shahd Mohamed Zidan
- Yasmeen Hamada Abdelhakam

The written documentation and the presentation are handed in with the course work, separately from this repository.
