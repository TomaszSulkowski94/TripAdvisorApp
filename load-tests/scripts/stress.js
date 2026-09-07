import http from 'k6/http';
import {check} from 'k6';

export const options = {
    scenarios: {
        stress: {
            executor: 'ramping-arrival-rate',
            startRate: 10,
            timeUnit: '1s',
            preAllocatedVUs: 150,
            stages: [
                {duration: '1m', target: 50},
                {duration: '2m', target: 100},
                {duration: '1m', target: 0},
            ],
        },
    },
    thresholds: {
        http_req_failed: ['rate<0.01'],
        checks: ['rate>0.99'],
    },
};

const URL = 'http://localhost:8080/localization-db/cities';
const AUTH_URL = 'http://localhost:8080/auth/token';
const USERNAME = 'johndoe@example.com';
const PASSWORD = 'password123';

export function setup() {
    const loginRes = http.post(
        AUTH_URL,
        JSON.stringify({username: USERNAME, password: PASSWORD}),
        {headers: {'Content-Type': 'application/json'}}
    );

    if (loginRes.status !== 200) {
        throw new Error(`Setup login failed: ${loginRes.status} — ${loginRes.body}`);
    }

    check(loginRes, {'login → 200': (r) => r.status === 200});

    const token = loginRes.body

    return {token};
}

export default function (data) {
    const authHeaders = {
        headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${data.token}`,
        },
    };

    const res = http.get(
        `${URL}`,
        authHeaders
    );

    check(res, {
        'Status is 200': (r) => r.status === 200,
        'Not a server error': (r) => r.status < 500,
        'Response has body': (r) => r.body && r.body.length > 0,
    });
}