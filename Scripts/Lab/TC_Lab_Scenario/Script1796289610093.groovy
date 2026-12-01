import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.util.KeywordUtil as KeywordUtil
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import groovy.json.JsonSlurper as JsonSlurper
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys

WebUI.openBrowser('')

CustomKeywords.'common.Auth.loginAs'(GlobalVariable.username, GlobalVariable.password)

WebUI.waitForElementVisible(findTestObject('Web/Home/lbl_welcome'), 15)

if (WebUI.verifyElementPresent(findTestObject('Web/Home/pnl_promo'), 3, FailureHandling.OPTIONAL)) {
    WebUI.click(findTestObject('Web/Home/btn_close_promo'))
}

WebUI.setText(findTestObject('Web/Home/txt_search'), term)

WebUI.click(findTestObject('Web/Home/btn_search'))

WebUI.waitForElementVisible(findTestObject('Web/Search/lst_results'), 15)

countBefore = WebUI.getText(findTestObject('Web/Header/lbl_cart_count'))

boolean ready = WebUI.waitForElementClickable(findTestObject('Web/Search/btn_add'), 15)

assert ready : 'Add to cart never became clickable'

WebUI.click(findTestObject('Web/Search/btn_add'))

// the confirm modal only appears with preset Lab scenario
if (WebUI.waitForElementVisible(findTestObject('Web/Search/btn_confirm_add'), 3)) {
    WebUI.click(findTestObject('Web/Search/btn_confirm_add'))
}

WebUI.waitForElementVisible(findTestObject('Web/Header/lbl_cart_count_is', [('count') : String.valueOf(Integer.parseInt(countBefore) + 1)]), 15)

WebUI.navigateToUrl(GlobalVariable.baseUrl + '/cart')

WebUI.verifyElementPresent(findTestObject('Web/Cart/lbl_item_name_is', [('name') : product]), 10)

def digits = { it.replaceAll(/\D/, '') as BigDecimal }

def rows = WebUI.findWebElements(findTestObject('Web/Cart/lbl_item_price'), 10)

def total = digits(WebUI.getText(findTestObject('Web/Cart/lbl_total')))

assert total == rows.sum { digits(it.text) } : 'Cart total is not the sum of the line amounts\'

WebUI.click(findTestObject('Web/Cart/btn_checkout'))

try {
    WebUI.switchToFrame(findTestObject('Web/Pay/frm_payment'), 10)

    WebUI.setText(findTestObject('Web/Pay/txt_reference'), 'TEST-001')

    WebUI.click(findTestObject('Web/Pay/btn_authorize'))

    WebUI.waitForElementVisible(findTestObject('Web/Pay/lbl_status_ok'), 10)
}
finally {
    WebUI.switchToDefaultContent()
}

WebUI.click(findTestObject('Web/Checkout/btn_date_tomorrow'))

WebUI.click(findTestObject('Web/Checkout/btn_pay'))

WebUI.waitForElementVisible(findTestObject('Web/Confirmation/lbl_message'), 15)

WebUI.verifyElementText(findTestObject('Web/Confirmation/lbl_message'), 'Thank you, your order is confirmed')

orderNumber = WebUI.getText(findTestObject('Web/Confirmation/lbl_order_number'))

WebUI.verifyMatch(orderNumber, 'ORD-\\d{8}-\\d{4}', true)

WebUI.navigateToUrl(GlobalVariable.baseUrl + '/orders')

WebUI.verifyElementText(findTestObject('Web/Orders/lbl_status'), 'Paid')

WebUI.closeBrowser()

