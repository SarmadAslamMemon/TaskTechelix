# TaskTec — Architecture Reference

**Stack:** Kotlin · Clean Architecture · MVVM · Hilt · Retrofit · Coroutines · StateFlow

---

## Folder Structure

```
app/src/main/
├── java/com/task/tasktec/
│   │
│   ├── TaskTecApp.kt               @HiltAndroidApp entry point
│   ├── MainActivity.kt             @AndroidEntryPoint · hosts Fragment
│   │
│   ├── data/                       ── DATA LAYER ──
│   │   ├── remote/
│   │   │   ├── api/
│   │   │   │   ├── ContactApiService.kt        Retrofit interface
│   │   │   │   └── dto/
│   │   │   │       ├── ApiResponseDto.kt        API wrapper (hasErrors, result)
│   │   │   │       ├── ClassRosterDto.kt        Raw roster from network
│   │   │   │       └── ContactDto.kt            Raw contact from network
│   │   │   └── mapper/
│   │   │       ├── ClassRosterMapper.kt         ClassRosterDto → ClassRoster
│   │   │       └── ContactMapper.kt             ContactDto → Contact
│   │   └── repository/
│   │       └── ContactRepositoryImpl.kt         Implements domain interface
│   │
│   ├── domain/                     ── DOMAIN LAYER ──
│   │   ├── model/
│   │   │   ├── ClassRoster.kt      Pure Kotlin entity (no Android imports)
│   │   │   └── Contact.kt          Pure Kotlin entity
│   │   ├── repository/
│   │   │   └── ContactRepository.kt            Interface (owned by domain)
│   │   └── usecase/
│   │       └── GetRostersUseCase.kt            invoke() → List<ClassRoster>
│   │
│   ├── presentation/               ── PRESENTATION LAYER ──
│   │   ├── contactlist/
│   │   │   ├── ContactListFragment.kt          @AndroidEntryPoint · View
│   │   │   ├── ContactListViewModel.kt         @HiltViewModel · StateFlow
│   │   │   ├── adapter/
│   │   │   │   ├── ClassRosterAdapter.kt       Outer ListAdapter (roster cards)
│   │   │   │   └── ContactListAdapter.kt       Inner ListAdapter (contact chips)
│   │   │   └── state/
│   │   │       └── ContactListUiState.kt       data class (isLoading, rosters, error)
│   │   ├── components/
│   │   │   └── CustomTextSwitch.kt             Reusable compound View (FrameLayout)
│   │   ├── mapper/
│   │   │   └── UiMapper.kt                     ClassRoster→ClassRosterUiModel
│   │   │                                        Contact→ContactUiModel
│   │   └── model/
│   │       ├── ClassRosterUiModel.kt           UI-ready roster (formattedTime)
│   │       └── ContactUiModel.kt               UI-ready contact
│   │
│   └── di/                         ── DI ──
│       ├── AppModule.kt             OkHttp · Retrofit · ContactApiService
│       └── RepositoryModule.kt      @Binds ContactRepositoryImpl → ContactRepository
│
└── res/
    ├── layout/
    │   ├── activity_main.xml               FragmentContainerView
    │   ├── fragment_contact_list.xml       Header + RecyclerView
    │   ├── item_class_roster.xml           CardView: header bar + child RV
    │   ├── item_contact.xml                Avatar + name + status icon
    │   └── layout_custom_text_switch.xml   Compound switch layout
    ├── values/
    │   ├── colors.xml      Named tokens only (no raw hex anywhere)
    │   ├── strings.xml     UI strings + content descriptions
    │   ├── themes.xml      colorPrimary=header_red, fontFamily=inter_regular
    │   └── attrs.xml       CustomTextSwitch styleable attrs
    ├── drawable/           Selectors, shapes, vector icons
    ├── color/              State-list color selectors
    └── font/               inter_regular/medium/semibold/bold
```

---

## Data Flow Diagram

```
  ┌─────────────────────────────────────────────────┐
  │                  NETWORK                        │
  │   mockfly API  ──►  ContactApiService           │
  │                       (Retrofit)                │
  └───────────────────┬─────────────────────────────┘
                      │ ApiResponseDto
                      ▼
  ┌─────────────────────────────────────────────────┐
  │                DATA LAYER                       │
  │                                                 │
  │  ClassRosterMapper / ContactMapper              │
  │  (DTO → Domain Model)                           │
  │              │                                  │
  │              ▼                                  │
  │  ContactRepositoryImpl                          │
  │  implements ◄── ContactRepository (interface)   │
  └──────────────────┬──────────────────────────────┘
                     │ List<ClassRoster>
                     ▼
  ┌─────────────────────────────────────────────────┐
  │                DOMAIN LAYER                     │
  │                                                 │
  │  GetRostersUseCase                              │
  │  invoke() → repository.getRosters()             │
  └──────────────────┬──────────────────────────────┘
                     │ List<ClassRoster>
                     ▼
  ┌─────────────────────────────────────────────────┐
  │              PRESENTATION LAYER                 │
  │                                                 │
  │  ContactListViewModel                           │
  │  ├── UiMapper: ClassRoster → ClassRosterUiModel │
  │  ├── searchQuery: MutableStateFlow<String>      │
  │  ├── _allRosters: MutableStateFlow<List<…>>     │
  │  ├── _isLoading / _error                        │
  │  └── state: StateFlow ◄── combine(all 4 above)  │
  │              │                                  │
  │              ▼  ContactListUiState              │
  │  ContactListFragment                            │
  │  ├── ClassRosterAdapter (outer RV)              │
  │  │   └── ClassRosterViewHolder                  │
  │  │       └── ContactListAdapter (inner RV)      │
  │  │           └── ContactViewHolder + Glide      │
  │  └── CustomTextSwitch (instructor mode)         │
  └─────────────────────────────────────────────────┘
```

---

## Layer Rules (what can import what)

| Layer        | Can import         | Cannot import          |
|--------------|--------------------|------------------------|
| `domain`     | nothing            | `data`, `presentation` |
| `data`       | `domain`           | `presentation`         |
| `presentation` | `domain` (models only via mapper) | `data` |
| `di`         | all layers         | —                      |

---

## Key Mapping Chain

```
Network          Data              Domain          Presentation
──────────       ──────────        ──────────      ──────────────
ApiResponseDto
ClassRosterDto ──► ClassRoster ──────────────────► ClassRosterUiModel
ContactDto     ──► Contact ────────────────────── ► ContactUiModel
                  (via Mapper)                     (via UiMapper)
```

---

## RecyclerView Architecture

```
rvClassRoster  (vertical, outer)
│  setHasFixedSize(true)
│  shared RecycledViewPool ◄─────────────────────┐
│                                                │
└── ClassRosterAdapter (ListAdapter)            │
    └── ClassRosterViewHolder                   │
        │  onViewRecycled → clearContacts()     │
        └── childRecyclerView (horizontal)      │
               setRecycledViewPool(pool) ────────┘
               setItemViewCacheSize(8)
               └── ContactListAdapter (ListAdapter)
                   └── ContactViewHolder
                         Glide.with(itemView)   ← lifecycle-safe
                         onViewRecycled → clearImage()
```
