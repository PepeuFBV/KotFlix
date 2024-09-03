import { uuidv4 } from 'https://jslib.k6.io/k6-utils/1.4.0/index.js'
import http from 'k6/http';
import {check, sleep} from 'k6';

export let options = {
    stages: [
        { duration: '30s', target: 20 }, // 20 VUs for 30 seconds
        { duration: '30s', target: 20 }, // Keep 20 VUs for 30 seconds
        { duration: '10s', target: 0 },  // Reduce VUs to 0 over 10 seconds
    ],
};

export default function () {

    const fakeEmail = `${uuidv4().replace(/W/, '')}@gmail.com`
    const fakePassword = 'password123!'

    let url = 'http://localhost:8080/user/auth/register';
    let payload = JSON.stringify({
        email: fakeEmail,
        password: fakePassword,
    });
    let params = {
        headers: {
            'Content-Type': 'application/json',
        },
    };
    let res = http.post(url, payload, params);


    // Answer validation
    check(res, {
        'status was 201': (r) => r.status === 201, 'response time is less than 200ms': (r) => r.timings.duration < 200,
    });

    sleep(1); // Simulates the waiting time between requests
}
