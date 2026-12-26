package com.jumparoundcreations.mva_sugarcounter.ui.components.productsUI

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jumparoundcreations.mva_sugarcounter.R
import com.jumparoundcreations.mva_sugarcounter.features.productListDisplayingFeature.ProductListState
import com.jumparoundcreations.mva_sugarcounter.features.productListDisplayingFeature.ProductStates
import com.jumparoundcreations.mva_sugarcounter.features.productListDisplayingFeature.ProductVM
import com.jumparoundcreations.mva_sugarcounter.ui.components.entryListUI.EmptyDataInfo
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProductUI() {
    // get an instance of the ViewModel
    val productVM: ProductVM = koinViewModel()

    val productListState by productVM.productListState.collectAsState()
    val deletionCheckboxes by productVM.deletionCheckboxes.collectAsState()
    val scrollState by productVM.productListScrollState.collectAsState()

    ProductsList(productVM, productListState, deletionCheckboxes, scrollState)

    ProductBottomSheet()
}

@Composable
fun ProductsList(
    productVM: ProductVM,
    productListState: ProductListState,
    deletionCheckboxes: ProductStates,
    scrollState: LazyListState,
) {
    val firstLetterProductMap = productListState.firstLetterProductMap
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScrollToSpecificLetter(
                productVM = productVM,
                scrollState = scrollState,
                firstLetters = productListState.firstLetters,
            )

            Text(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                text = stringResource(id = R.string.productPlural),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val accessibilityNumberOfEntries =
                    stringResource(R.string.accessibility_number_of_entries)
                Text(
                    modifier =
                        Modifier
                            .padding(2.dp)
                            .semantics {
                                contentDescription =
                                    accessibilityNumberOfEntries + firstLetterProductMap.flatMap { it.value }.size.toString()
                            },
                    text = firstLetterProductMap.flatMap { it.value }.size.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
                IconButton(
                    modifier =
                        Modifier
                            .padding(2.dp),
                    onClick = {
                        if (deletionCheckboxes.deletionCheckboxesDisplayed) {
                            productVM.actionHideDeletionCheckboxes()
                        } else {
                            productVM.actionShowDeletionCheckboxes()
                        }
                    },
                ) {
                    Icon(
                        modifier = Modifier.size(28.dp),
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.accessibility_delete_products),
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(8.dp), thickness = 3.dp)

        if (deletionCheckboxes.deletionCheckboxesDisplayed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Button(
                    modifier = Modifier.padding(8.dp),
                    onClick = { productVM.actionDeleteCheckedProducts() },
                ) {
                    Text(stringResource(id = R.string.general_delete))
                }
            }
        }

        LazyColumn(state = scrollState) {
            if (firstLetterProductMap.isNotEmpty()) {
                items(productListState.firstLetters) { letter ->
                    Text(
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        text = letter.toString(),
                    )

                    Column {
                        firstLetterProductMap.getValue(letter).forEach { product ->
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            productVM.actionChangeProductBottomSheetShown(
                                                true,
                                                product,
                                            )
                                        },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = product.productName)
                                if (deletionCheckboxes.deletionCheckboxesDisplayed) {
                                    Checkbox(
                                        modifier =
                                            Modifier
                                                .align(Alignment.CenterEnd)
                                                .padding(end = 12.dp),
                                        checked = product.deletionCheckbox,
                                        onCheckedChange = {
                                            productVM.actionChangeDeleteCheckbox(product)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .fillParentMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        EmptyDataInfo(stringResource(id = R.string.no_cateogries_yet_description))
                    }
                }
            }
        }
    }
}
