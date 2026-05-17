<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { getMe } from "../services/api";

const router = useRouter();
const username = ref("");

onMounted(async () => {
  const res = await getMe();

  if (res.username) {
    username.value = res.username;
  } else {
    router.push("/");
  }
});

function logout() {
  localStorage.removeItem("token");
  router.push("/");
}
</script>

<template>
  <div class="page">
    <div class="home-container">
      <h1>Welcome to the App</h1>

      <p>Hello, {{ username }}</p>

      <button @click="logout">Logout</button>
    </div>
  </div>
</template>

<style scoped>
.page {
  margin: 0;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f3f5f9;
  font-family: Arial;
}

.home-container {
  background: white;
  padding: 50px;
  border-radius: 25px;
  text-align: center;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
}

h1 {
  margin-bottom: 10px;
}

p {
  font-size: 20px;
  margin-bottom: 30px;
}

button {
  padding: 15px 30px;
  border: none;
  border-radius: 30px;
  background: black;
  color: white;
  cursor: pointer;
  font-size: 16px;
}
</style>