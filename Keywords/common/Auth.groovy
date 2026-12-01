package common

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable

public class Auth {
	/**
	 * Logs in on the Demo Shop login page. The browser must already be open.
	 * One action per keyword: it doesn't open the browser and doesn't check the result.
	 * @param username the user name
	 * @param encryptedPassword the password, encrypted with Help > Encrypt Text
	 */
	@Keyword
	def loginAs(String username, String encryptedPassword) {
		WebUI.navigateToUrl(GlobalVariable.baseUrl + '/login')
		WebUI.setText(findTestObject('Web/Login/txt_username'), username)
		WebUI.setEncryptedText(findTestObject('Web/Login/txt_password'), encryptedPassword)
		WebUI.click(findTestObject('Web/Login/btn_login'))
	}
}
