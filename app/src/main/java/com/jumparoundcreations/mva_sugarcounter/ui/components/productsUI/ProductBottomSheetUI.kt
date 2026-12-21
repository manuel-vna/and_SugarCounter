package com.jumparoundcreations.mva_sugarcounter.ui.components.productsUI

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jumparoundcreations.mva_sugarcounter.R
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.GramCountMode
import com.jumparoundcreations.mva_sugarcounter.features.productListDisplayingFeature.ProductVM
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductBottomSheet() {
    val productVM: ProductVM = koinViewModel()
    val productBottomSheet by productVM.productBottomSheetShown.collectAsState()
    val clickedProduct by productVM.clickedProduct.collectAsState()
    val entrySugarForClickedProduct by productVM.entrySugarForClickedProduct.collectAsState()

    if (productBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                productVM.actionChangeProductBottomSheetShown(
                    false,
                    null,
                )
            },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    modifier = Modifier.padding(bottom = 36.dp),
                    text = clickedProduct.productName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )

                if (entrySugarForClickedProduct.category.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            modifier = Modifier.padding(start = 24.dp, bottom = 16.dp),
                            text = stringResource(R.string.product_bottom_sheet_sugar_value),
                        )
                        Spacer(modifier = Modifier.padding(12.dp))
                        Text(
                            modifier = Modifier.padding(end = 24.dp, bottom = 16.dp),
                            text =
                                if (entrySugarForClickedProduct.entryType == GramCountMode.PerHundred) {
                                    stringResource(
                                        R.string.product_bottom_sheet_per_hundred_gram,
                                        entrySugarForClickedProduct.gramPerHundred ?: "?",
                                    )
                                } else {
                                    stringResource(
                                        R.string.product_bottom_sheet_per_piece_gram,
                                        entrySugarForClickedProduct.gramPerPiece ?: "?",
                                    )
                                },
                        )
                    }
                }

                if (!clickedProduct.barcodeNumber.isNullOrEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            modifier = Modifier.padding(start = 24.dp, bottom = 16.dp),
                            text =
                                stringResource(
                                    R.string.product_bottom_sheet_barcode,
                                ),
                        )
                        Spacer(modifier = Modifier.padding(12.dp))
                        Text(
                            modifier = Modifier.padding(end = 24.dp, bottom = 16.dp),
                            text = clickedProduct.barcodeNumber.orEmpty(),
                        )
                    }
                }

                if (clickedProduct.brand.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            modifier = Modifier.padding(start = 24.dp, bottom = 16.dp),
                            text =
                                stringResource(
                                    R.string.product_bottom_sheet_brand,
                                ),
                        )
                        Spacer(modifier = Modifier.padding(12.dp))
                        Text(
                            modifier = Modifier.padding(end = 24.dp, bottom = 16.dp),
                            text = clickedProduct.brand,
                        )
                    }
                }

                if (clickedProduct.countriesAvailableIn.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            modifier = Modifier.padding(start = 24.dp, bottom = 16.dp),
                            text =
                                stringResource(
                                    R.string.product_bottom_sheet_countriesAvailableIn,
                                ),
                        )
                        Spacer(modifier = Modifier.padding(12.dp))
                        Text(
                            modifier = Modifier.padding(end = 24.dp, bottom = 16.dp),
                            text = clickedProduct.countriesAvailableIn,
                        )
                    }
                }

                Spacer(modifier = Modifier.padding(60.dp))
            }
        }
    }
}
