import http from 'k6/http';
import {check} from 'k6';

const BASE_URL = 'http://localhost:8080';
const USERNAME = 'johndoe@example.com';
const PASSWORD = 'password123';


export function setup() {
    const loginRes = http.post(
        `${BASE_URL}/auth/token`,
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


    checkCities(authHeaders);
    const idAddedCity = addCityToDb(authHeaders);
    checkAddedCity(idAddedCity, authHeaders);
    removeCity(idAddedCity, authHeaders)
    checkCities(authHeaders);
}

function checkCities(authHeaders) {

    const response = http.get(
        `${BASE_URL}/localization-db/cities`,
        authHeaders
    )

    check(response, {
        'Status is 200': (r) => r.status === 200,
        'Not a server error': (r) => r.status < 500,
        'Response has body': (r) => r.body && r.body.length > 0,
        'City not already added': (r) => !r.json().some(city => city.name === 'Szczecin'),
    });
}

function checkAddedCity(idAddedCity, authHeaders) {

    const response = http.get(
        `${BASE_URL}/localization-db/city/${idAddedCity}`,
        authHeaders
    )

    check(response, {
        'Status is 200': (r) => r.status === 200,
        'Not a server error': (r) => r.status < 500,
        'Response has body': (r) => r.body && r.body.length > 0,
        'City is already added': (r) => r.json().name === 'Szczecin',
    });
}

function removeCity(idAddedCity, authHeaders) {

    const response = http.del(
        `${BASE_URL}/localization-db/${idAddedCity}`,
        null,
        authHeaders
    )

    check(response, {
        'Status delete is 200': (r) => r.status === 200,
        'Not a server error': (r) => r.status < 500
    });
}


function addCityToDb(authHeaders) {
    const postBody = JSON.stringify({
        name: 'Szczecin',
        latitude: 53.4285,
        longitude: 14.5528,
        timezone: 'Europe/Warsaw',
        country: 'Poland',
        countryCode: 'PL',
        district: 'West Pomeranian Voivodeship'
    });

    const response = http.post(
        `${BASE_URL}/localization-db/city`,
        postBody,
        authHeaders,
    )

    check(response, {
        'Status is 201': (r) => r.status === 201,
        'Not a server error': (r) => r.status < 500,
    });

    return response.headers['Location']?.split('/').pop();
}