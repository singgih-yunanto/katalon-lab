// Day 3, slide 7: a Jenkins pipeline for the smoke suites (web, then API).
// Checkout -> Run (katalonc in the Katalon Docker image) -> Publish (JUnit + HTML) -> Gate.
//
// Needs, in Jenkins:
//   - a Docker-capable agent
//   - credential "katalon-api-key"       (Secret text): your Katalon API key. katalonc needs a Runtime Engine license.
//   - credential "demo-shop-password"    (Secret text): the test account's password, Katalon-encrypted
//   - Demo Shop reachable from the agent, e.g. demo-shop.exe -host 0.0.0.0 on a lab PC (set DEMO_SHOP_URL)
//
// Not yet run on a real Jenkins: check the image tag and the report path on your version before the demo.
pipeline {
    agent {
        docker {
            image 'katalonstudio/katalon:latest'   // pin the tag that matches your Studio version (11.7.0)
            args '-u root'
        }
    }
    environment {
        KATALON_API_KEY = credentials('katalon-api-key')
        DEMO_SHOP_PASSWORD = credentials('demo-shop-password')
        DEMO_SHOP_URL = 'http://lab-pc:8080'
    }
    options {
        timeout(time: 20, unit: 'MINUTES')   // a smoke gate should take minutes, not tens of minutes
    }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Smoke') {
            steps {
                // Linux agent: test case and object paths are case-sensitive here, unlike on Windows.
                // Web first: its checkout leaves the paid order the API suite reads.
                sh '''
                    run_suite() {
                        katalonc -noSplash -runMode=console \
                            -projectPath="$WORKSPACE/katalon-lab.prj" \
                            -testSuitePath="$1" \
                            -executionProfile="default" \
                            -browserType="Chrome (headless)" \
                            -retry=0 \
                            -apiKey="$KATALON_API_KEY" \
                            -g_baseUrl="$DEMO_SHOP_URL" \
                            -g_baseApi="$DEMO_SHOP_URL/api" \
                            -g_password="$DEMO_SHOP_PASSWORD" \
                            --config -webui.autoUpdateDrivers=true
                    }
                    run_suite "Test Suites/Web/TS_Web_Smoke"
                    run_suite "Test Suites/API/TS_API"
                '''
            }
        }
    }
    post {
        always {
            junit allowEmptyResults: true, testResults: 'Reports/**/JUnit_Report.xml'
            archiveArtifacts artifacts: 'Reports/**', allowEmptyArchive: true
        }
        failure {
            echo 'Smoke failed: the deploy stops here (the gate).'
        }
    }
}
