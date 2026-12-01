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

Mobile.startApplication(GlobalVariable.appPath, true)

// slide 8: wait for the first screen, never a fixed delay (a cold start can take 18 s)
Mobile.waitForElementPresent(findTestObject('Mobile/Login/txt_username'), 30)

Mobile.setText(findTestObject('Mobile/Login/txt_username'), GlobalVariable.username, 10)

Mobile.setEncryptedText(findTestObject('Mobile/Login/txt_password'), GlobalVariable.password, 10)

// slide 7: an open keyboard hides Log in; harmless when no keyboard is open
Mobile.hideKeyboard(FailureHandling.OPTIONAL)

Mobile.tap(findTestObject('Mobile/Login/btn_login'), 10)

// the location question is Android's own dialog: while it is open the app's elements are not reported
if (Mobile.waitForElementPresent(findTestObject('Mobile/System/btn_permission_allow'), 10)) {
    Mobile.tap(findTestObject('Mobile/System/btn_permission_allow'), 5)
}

boolean listed = Mobile.waitForElementPresent(findTestObject('Mobile/Home/lst_products'), 20)

assert listed : 'The product list never appeared'

int countBefore = Integer.parseInt(Mobile.getText(findTestObject('Mobile/Home/lbl_cart_count'), 10))

Mobile.tap(findTestObject('Mobile/Home/btn_add_mouse'), 10)

boolean counted = Mobile.waitForElementPresent(findTestObject('Mobile/Home/lbl_cart_count_is', [('count') : String.valueOf(countBefore + 1)]), 15)

assert counted : 'The cart badge did not go up by one'

Mobile.tap(findTestObject('Mobile/Home/btn_cart'), 10)

boolean loaded = Mobile.waitForElementPresent(findTestObject('Mobile/Cart/lbl_item_price_first'), 15)

assert loaded : 'The cart never loaded'

String cartTotal = Mobile.getText(findTestObject('Mobile/Cart/lbl_total'), 10)

Mobile.tap(findTestObject('Mobile/Cart/btn_checkout'), 10)

Mobile.setText(findTestObject('Mobile/Checkout/txt_reference'), 'TEST-001', 10)

Mobile.hideKeyboard(FailureHandling.OPTIONAL)

Mobile.tap(findTestObject('Mobile/Checkout/btn_pay'), 10)

boolean confirmed = Mobile.waitForElementAttributeValue(findTestObject('Mobile/Confirmation/lbl_message'), 'text', 'Thank you, your order is confirmed', 20)

assert confirmed : 'No order confirmation'

String orderNumber = Mobile.getText(findTestObject('Mobile/Confirmation/lbl_order_number'), 10)

Mobile.verifyMatch(orderNumber, 'ORD-\\d{8}-\\d{4}', true)

Mobile.verifyElementText(findTestObject('Mobile/Confirmation/lbl_order_status'), 'Paid')

def digits = { it.replaceAll(/\D/, '') }

// the total on the confirmation is the total the cart showed
Mobile.verifyEqual(digits(Mobile.getText(findTestObject('Mobile/Confirmation/lbl_total'), 10)), digits(cartTotal))

Mobile.closeApplication()

// cross-layer check: same order, seen through the API
WebUI.callTestCase(findTestCase('Common/CM_API_Token'), [:], FailureHandling.STOP_ON_FAILURE)

def paid = WS.sendRequest(findTestObject('API/Orders/GET_All_Orders', [('status') : 'paid']))

WS.verifyResponseStatusCode(paid, 200)

def numbers = new JsonSlurper().parseText(paid.getResponseBodyContent())*.number

assert numbers.contains(orderNumber) : "Order ${orderNumber} is not in GET /orders?status=paid"

