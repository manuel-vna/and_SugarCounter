# SaveProductInDatabaseUseCase

When the user taps **Save** on the Counter screen, `SaveProductInDatabaseUseCase` checks the scanned barcode first, then the entered product name. Each name and each non-empty barcode must be unique in `product_table`. Products can be saved without a barcode or sugar data. A blank product name skips the save.

## Overview of the entire use case

| Scanned barcode | Entered product name | Action | Code reference |
|---|---|---|---|
| Already saved | Matches the scanned product | Keep the name and refresh the metadata. | `SaveResult.Rescanned` → `refreshProductMetadataUseCase(...)` |
| Already saved | Unused | Rename the scanned product and refresh the metadata. | `dao.updateProductOnEdit(...)` → `SaveResult.Rescanned` |
| Already saved | Belongs to another product | Show the name conflict dialog. Leave both products unchanged. | `dao.getProductByProductName(productName) != null` → `SaveResult.NameConflict` |
| New | Unused | Insert a new product with the scanned barcode. | `dao.insertProduct(...)` |
| New | Belongs to a product with a different barcode | Show the name conflict dialog. Keep the existing barcode. | `!existing.barcodeNumber.isNullOrBlank()` → `SaveResult.NameConflict` |
| New | Belongs to a product without a barcode | Assign its first barcode and save any available API metadata. | `dao.linkFirstBarcode(...)` |
| No barcode scanned | Unused | Insert a new product without a barcode. | `dao.insertProduct(...)` with `barcode.ifEmpty { null }` |
| No barcode scanned | Already saved | Leave the existing product unchanged. | Skip `else if (barcode.isNotEmpty())` and return `SaveResult.Saved` |

On a rescan, `EntrySavingViewModel` calls `RefreshProductMetadataUseCase` to update the brand and countries of availability. Missing API values leave stored values intact. The product name always comes from the Counter screen.

## Why use `withTransaction`?

`database.withTransaction { ... }` groups the barcode and name checks with the resulting insert or update. This prevents another save from taking the same name between the check and the write. If an exception escapes the block, Room rolls back its changes. The API refresh runs afterward so the database does not wait for the network.

In Kotlin, `return@withTransaction SaveResult.NameConflict` exits the block early with that result. If execution reaches the end, the last expression, `SaveResult.Saved`, supplies the result. The outer `return database.withTransaction { ... }` passes the result back to the caller of `invoke()`.
