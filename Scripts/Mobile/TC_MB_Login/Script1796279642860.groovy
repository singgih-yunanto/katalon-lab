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

boolean home = Mobile.waitForElementPresent(findTestObject('Mobile/Home/lbl_welcome'), 15)

assert home : 'Login did not reach the product list'

Mobile.verifyElementText(findTestObject('Mobile/Home/lbl_welcome'), 'Welcome, ' + GlobalVariable.username)

if (closeApp) {
    Mobile.closeApplication()
}

