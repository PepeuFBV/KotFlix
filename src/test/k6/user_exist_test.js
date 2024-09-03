import { uuidv4 } from 'https://jslib.k6.io/k6-utils/1.4.0/index.js';
import http from 'k6/http';
import { check, sleep } from 'k6';

export let options = {
    stages: [
        { duration: '30s', target: 20 }, // 20 VUs for 30 seconds
        { duration: '30s', target: 20 }, // Keep 20 VUs for 30 seconds
        { duration: '10s', target: 0 },  // Reduce VUs to 0 over 10 seconds
    ],
};

export default function () {

    // Firstly create fake users to guarantee they exist in the database
    const existingEmail = `${uuidv4()}@gmail.com`;
    const existingPassword = 'password123!';
    const createUrl = 'http://localhost:8080/user/auth/register';
    const createPayload = JSON.stringify({
        email: existingEmail,
        password: existingPassword,
    });
    const createParams = {
        headers: {
            'Content-Type': 'application/json',
        },
    };
    // Create the user
    http.post(createUrl, createPayload, createParams);


    // Now login for the created user
    const loginUrl = 'http://localhost:8080/user/auth/login';
    const loginPayload = JSON.stringify({
        email: existingEmail,
        password: existingPassword,
    });
    const checkParams = {
        headers: {
            'Content-Type': 'application/json',
        },
    };
    // Login with the user
    const res = http.post(checkUrl, checkPayload, checkParams);


    // Answer validation
    check(res, {
        'status was 200': (r) => r.status === 200, // Await a 200 status code
        'could login': (r) => r.json().token !== "" || r.json().token !== null, // Checks if the user exists by verifying if the token is not empty
        'response time is less than 200ms': (r) => r.timings.duration < 200, // Verifies if the response time is less than 200ms
    });

    sleep(1); // Simulates the waiting time between requests
}
