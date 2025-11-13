# Collatz Explorer

A **multi-threaded Collatz Conjecture explorer** with both **CLI** and **GUI** interfaces, implemented in **Java**.  
This project was developed as a technical interview assignment for **Solver IT**.

---

## Features

- **GUI & CLI modes**: switch between a full-featured GUI and a Linux-style command-line interface.
- **Multi-threaded execution**: calculate multiple sequences in parallel using `CompletableFuture` and `ExecutorService`.
- **Progress streaming**: intermediate sequence values are streamed back in real-time.
- **Range calculation**: supports single numbers or ranges of arbitrary length (with progress bars for CLI and dynamic panels in GUI).
- **Immutable big implementation**: custom `BigUInt` implementation handles numbers larger than Java `long`.
- **Caching**: stores previously computed sequences to improve performance across runs.
- **Logging**: uses `log4j2` for debug and info output, configurable for CLI or GUI mode.
