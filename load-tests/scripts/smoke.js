import http from 'k6/http';
import {check, sleep} from 'k6';

export const options = {
    vus: 1,
    iterations: 10,
    thresholds: {
        http_req_failed: ['rate<0.01'],
        checks: ['rate>0.99'],
    },
};

const BASE_URL = 'http://localhost:8080';

const endpoints = [
    '/auth/ping',
    '/trip/ping',
    '/routing/ping',
    '/advices/ping',
    '/localization/ping',
    '/localization-db/ping',
    '/user/ping',
    '/weather/ping'
];

export default function () {

    endpoints.forEach((endpoint) => {
        const res = http.get(`${BASE_URL}${endpoint}`);
        check(res, {
            [`${endpoint} → 200`]: (r) => r.status === 200,
        });
    })

    sleep(1);
}