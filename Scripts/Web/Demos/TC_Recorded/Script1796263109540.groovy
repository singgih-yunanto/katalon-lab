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

WebUI.navigateToUrl('http://localhost:8080/login')

WebUI.setText(findTestObject('Web/Login/txt_username'), 'demo_user')

WebUI.setEncryptedText(findTestObject('Web/Login/txt_password'), 'lGd91Iy9Cq9yDDbjFQhrjw==')

WebUI.click(findTestObject('Web/Login/btn_login'))

WebUI.setText(findTestObject('Web/Home/txt_search'), 'laptop')

WebUI.click(findTestObject('Web/Home/btn_search'))

WebUI.waitForElementClickable(findTestObject('Web/Search/btn_add'), 15)

WebUI.click(findTestObject('Web/Search/btn_add'))

WebUI.waitForElementVisible(findTestObject('Web/Header/lbl_cart_count_is', [('count') : '1']), 15)

WebUI.verifyElementText(findTestObject('Web/Header/lbl_cart_count'), '1')

WebUI.closeBrowser()

