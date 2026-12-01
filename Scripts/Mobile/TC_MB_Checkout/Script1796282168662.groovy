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

WebUI.callTestCase(findTestCase('Mobile/TC_MB_Add_To_Cart'), [('closeApp') : false], FailureHandling.STOP_ON_FAILURE)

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

