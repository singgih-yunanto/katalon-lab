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

WebUI.callTestCase(findTestCase('Common/CM_API_Token'), [:], FailureHandling.STOP_ON_FAILURE)

def created = WS.sendRequest(findTestObject('API/Orders/POST_Order'))

WS.verifyResponseStatusCode(created, 201)

def orderId = new JsonSlurper().parseText(created.getResponseBodyContent()).id

try {
    def read = WS.sendRequest(findTestObject('API/Orders/GET_Order', [('orderId') : orderId]))

    WS.verifyResponseStatusCode(read, 200)

    WS.verifyElementPropertyValue(read, 'id', orderId)

    def updated = WS.sendRequest(findTestObject('API/Orders/PUT_Order', [('orderId') : orderId, ('status') : 'SHIPPED']))

    WS.verifyResponseStatusCode(updated, 200)

    WS.verifyElementPropertyValue(updated, 'status', 'SHIPPED')
}
finally {
    def deleted = WS.sendRequest(findTestObject('API/Orders/DELETE_Order', [('orderId') : orderId]))

    WS.verifyResponseStatusCode(deleted, 204)
}

