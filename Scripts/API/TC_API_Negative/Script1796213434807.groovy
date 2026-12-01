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
    // 1. no token: 401 unauthorized
    GlobalVariable.token = ''

    def resp = WS.sendRequest(findTestObject('API/Orders/GET_Order', [('orderId') : orderId]))

    WS.verifyResponseStatusCode(resp, 401)

    WS.verifyElementPropertyValue(resp, 'code', 'unauthorized')

    // 2. another user's order: 403 forbidden
    WebUI.callTestCase(findTestCase('Common/CM_API_Token'), [('username') : 'qa_user'], FailureHandling.STOP_ON_FAILURE)

    resp = WS.sendRequest(findTestObject('API/Orders/GET_Order', [('orderId') : orderId]))

    WS.verifyResponseStatusCode(resp, 403)

    WS.verifyElementPropertyValue(resp, 'code', 'forbidden')

    WebUI.callTestCase(findTestCase('Common/CM_API_Token'), [:], FailureHandling.STOP_ON_FAILURE)

    // 3. missing field: 400, field = items
    resp = WS.sendRequest(findTestObject('API/Orders/POST_Order_Raw', [('body') : '{}']))

    WS.verifyResponseStatusCode(resp, 400)

    WS.verifyElementPropertyValue(resp, 'field', 'items')

    // 4. wrong type: 400, field = items[0].qty
    resp = WS.sendRequest(findTestObject('API/Orders/POST_Order_Raw', [('body') : '{"items":[{"productId":1,"qty":"two"}]}']))

    WS.verifyResponseStatusCode(resp, 400)

    WS.verifyElementPropertyValue(resp, 'field', 'items[0].qty')

    // 5. unknown id: 404 not_found
    resp = WS.sendRequest(findTestObject('API/Orders/GET_Order', [('orderId') : '9999']))

    WS.verifyResponseStatusCode(resp, 404)

    WS.verifyElementPropertyValue(resp, 'code', 'not_found')

    // 6. expired token (preset Short-lived API tokens). allowed-delay: the token has to age, the one fixed wait in the project
    if (includeExpired) {
        WebUI.callTestCase(findTestCase('Common/CM_API_Token'), [:], FailureHandling.STOP_ON_FAILURE)

        WebUI.delay(35) // allowed-delay: the token has to age past its 30 s lifetime

        resp = WS.sendRequest(findTestObject('API/Orders/GET_Order', [('orderId') : orderId]))

        WS.verifyResponseStatusCode(resp, 401)

        WS.verifyElementPropertyValue(resp, 'code', 'token_expired')
    }
}
finally {
    WebUI.callTestCase(findTestCase('Common/CM_API_Token'), [:], FailureHandling.STOP_ON_FAILURE)

    def deleted = WS.sendRequest(findTestObject('API/Orders/DELETE_Order', [('orderId') : orderId]))

    WS.verifyResponseStatusCode(deleted, 204)
}

