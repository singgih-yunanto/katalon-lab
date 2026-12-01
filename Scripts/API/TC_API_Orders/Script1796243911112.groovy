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

def list = WS.sendRequest(findTestObject('API/Orders/GET_All_Orders', [('status') : 'paid']))

WS.verifyResponseStatusCode(list, 200)

def orders = new JsonSlurper().parseText(list.getResponseBodyContent())

if (orders.isEmpty()) {
    KeywordUtil.markFailedAndStop('No paid order yet: run Web/TC_Checkout first')
}

def resp = WS.sendRequest(findTestObject('API/Orders/GET_Order', [('orderId') : orders.first().id]))

WS.verifyResponseStatusCode(resp, 200)

WS.verifyElementPropertyValue(resp, 'status', 'PAID')

// unverified on 11.7.0: the keyword name and whether it takes the schema text (open item in CLAUDE.md)
WS.validateJsonAgainstSchema(resp, new URL(GlobalVariable.baseApi + '/schemas/order.json').text)

def body = new JsonSlurper().parseText(resp.getResponseBodyContent())

assert body.total == body.items.sum { it.price * it.qty } : 'total is not the sum of price x qty'

