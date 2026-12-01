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

WebUI.callTestCase(findTestCase('Mobile/TC_MB_Login'), [('closeApp') : false], FailureHandling.STOP_ON_FAILURE)

boolean listed = Mobile.waitForElementPresent(findTestObject('Mobile/Home/lst_products'), 20)

assert listed : 'The product list never appeared'

int countBefore = Integer.parseInt(Mobile.getText(findTestObject('Mobile/Home/lbl_cart_count'), 10))

// slide 8: Android only reports what is on screen
Mobile.scrollToText('Webcam HD 1080p')

Mobile.tap(findTestObject('Mobile/Home/btn_add_webcam'), 10)

boolean counted = Mobile.waitForElementPresent(findTestObject('Mobile/Home/lbl_cart_count_is', [('count') : String.valueOf(countBefore + 1)]), 15)

assert counted : 'The cart badge did not go up by one'

Mobile.verifyElementText(findTestObject('Mobile/Home/lbl_message'), 'Added to cart: Webcam HD 1080p')

if (closeApp) {
    Mobile.closeApplication()
}

