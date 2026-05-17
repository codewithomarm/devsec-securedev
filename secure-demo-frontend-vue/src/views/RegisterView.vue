<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { register } from "../services/api";

const router = useRouter();

const username = ref("");
const email = ref("");
const password = ref("");

const error = ref("");
const fieldErrors = ref({});

async function handleRegister() {
  error.value = "";
  fieldErrors.value = {};

  const res = await register({
    username: username.value,
    email: email.value,
    password: password.value
  });

  if (res.token) {
    localStorage.setItem("token", res.token);
    router.push("/home");
    return;
  }

  error.value = res.message || "Validation failed";

  if (res.fieldErrors) {
    fieldErrors.value = res.fieldErrors;
  }
}
</script>

<template>
  <div class="page">
    <div class="auth-container">
      <h1 class="auth-title">Create Account</h1>

      <div v-if="error" class="error-message">
        {{ error }}
      </div>

      <form @submit.prevent="handleRegister">
        <div class="input-group">
          <input
            v-model="username"
            type="text"
            placeholder="Username"
            required
            minlength="3"
            maxlength="30"
          />
          <small v-if="fieldErrors.username" class="field-error">
            {{ fieldErrors.username }}
          </small>
        </div>

        <div class="input-group">
          <input
            v-model="email"
            type="email"
            placeholder="Email"
            required
          />
          <small v-if="fieldErrors.email" class="field-error">
            {{ fieldErrors.email }}
          </small>
        </div>

        <div class="input-group">
          <input
            v-model="password"
            type="password"
            placeholder="Password"
            required
          />
          <small v-if="fieldErrors.password" class="field-error">
            {{ fieldErrors.password }}
          </small>
        </div>

        <button class="create-btn">Create account</button>
      </form>

      <div class="login-section">
        <span>Have an account?</span>
        <router-link to="/"> Log in here </router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f3f5f9;
  font-family: Arial, Helvetica, sans-serif;
}

.auth-container {
  width: 400px;
  background: white;
  border-radius: 30px;
  padding: 40px 35px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
}

.auth-title {
  text-align: center;
  margin-bottom: 30px;
  font-size: 28px;
  font-weight: bold;
}

.error-message {
  background: #ffe5e5;
  color: #d10000;
  padding: 14px;
  border-radius: 14px;
  margin-bottom: 20px;
  text-align: center;
  font-size: 14px;
  font-weight: bold;
}

.input-group {
  margin-bottom: 18px;
}

.input-group input {
  width: 100%;
  padding: 18px 20px;
  border: none;
  border-radius: 18px;
  background: #f1f1f1;
  font-size: 16px;
  outline: none;
  box-sizing: border-box;
}

.field-error {
  display: block;
  color: #d10000;
  font-size: 12px;
  margin-top: 6px;
  padding-left: 5px;
}

.create-btn {
  width: 100%;
  padding: 18px;
  border: none;
  border-radius: 40px;
  background: black;
  color: white;
  font-size: 17px;
  font-weight: bold;
  cursor: pointer;
  margin-top: 10px;
}

.login-section {
  margin-top: 35px;
  text-align: center;
  font-size: 16px;
  color: #555;
}

a {
  color: black;
  font-weight: bold;
  text-decoration: underline;
}
</style>