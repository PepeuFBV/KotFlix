import { uuidv4 } from 'https://jslib.k6.io/k6-utils/1.4.0/index.js';
import http from 'k6/http';
import { check, sleep } from 'k6';

export let options = {
    scenarios: {
        extra_small_load: {
            executor: 'ramping-vus', // Use ramping VUs for the moderate load scenario
            stages: [
                { duration: '10s', target: 20 },   // Ramp up to 20 VUs over 10 seconds
                { duration: '30s', target: 20 },    // Stay at 20 VUs for 30 seconds
                { duration: '10s', target: 0 },    // Ramp down to 0 VUs over 10 seconds
            ],
        },
        small_load: {
            executor: 'ramping-vus', // Use ramping VUs for the moderate load scenario
            stages: [
                { duration: '10s', target: 100 },   // Ramp up to 100 VUs over 10 seconds
                { duration: '30s', target: 100 },    // Stay at 100 VUs for 30 seconds
                { duration: '10s', target: 0 },    // Ramp down to 0 VUs over 10 seconds
            ],
            startTime: '50s' // Start the scenario at the end of the previous scenario
        },
        medium_load: {
            executor: 'ramping-vus', // Use ramping VUs for the moderate load scenario
            stages: [
                { duration: '25s', target: 500 },   // Ramp up to 500 VUs over 25 seconds
                { duration: '45s', target: 500 },    // Stay at 500 VUs for 45 seconds
                { duration: '25s', target: 0 },    // Ramp down to 0 VUs over 25 seconds
            ],
            startTime: '100s' // Start the scenario at the end of the previous scenario
        },
        high_load: {
            executor: 'ramping-vus', // Use ramping VUs for the high load scenario
            stages: [
                { duration: '45s', target: 1000 },  // Ramp up to 1000 VUs over 45 seconds
                { duration: '1m', target: 1000 },  // Stay at 1000 VUs for 1 minute
                { duration: '45s', target: 0 },    // Ramp down to 0 VUs over 45 seconds
            ],
            startTime: '195s' // Start the scenario at the end of the previous scenario
        },
    },
};

export default function() {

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


    // Now checks if the user exists
    const loginUrl = 'http://localhost:8080/user/auth/user_exists';
    const loginPayload = JSON.stringify({
        email: existingEmail
    });
    const loginParams = {
        headers: {
            'Content-Type': 'application/json',
        },
    };
    // Check if the user exists
    const res = http.post(loginUrl, loginPayload, loginParams);


    // Answer validation
    check(res, {
        'status was 200': (r) => r.status === 200, // Await a 200 status code
        'response time is less than 50ms': (r) => r.timings.duration < 50,
        'response time is less than 200ms': (r) => r.timings.duration < 200,
        'response time is less than 500ms': (r) => r.timings.duration < 500,
        'response time is less than 1000ms': (r) => r.timings.duration < 1000,
    });

    sleep(1); // Simulates the waiting time between requests
}
