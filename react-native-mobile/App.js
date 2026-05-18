import "./global.css";

import React, { useEffect, useMemo, useState } from "react";
import {
  ActivityIndicator,
  Alert,
  KeyboardAvoidingView,
  Modal,
  Platform,
  Pressable,
  SafeAreaView,
  ScrollView,
  StatusBar,
  Switch,
  Text,
  TextInput,
  useWindowDimensions,
  View
} from "react-native";
import AsyncStorage from "@react-native-async-storage/async-storage";
import * as Google from "expo-auth-session/providers/google";
import * as WebBrowser from "expo-web-browser";

WebBrowser.maybeCompleteAuthSession();

const COMPUTER_WIFI_API_URL = "http://192.168.1.35:9090/";
const API_BASE_URL = Platform.OS === "web" ? "http://localhost:9090/" : COMPUTER_WIFI_API_URL;
const GOOGLE_WEB_CLIENT_ID = "replace-with-your-google-web-client-id.apps.googleusercontent.com";
const GOOGLE_ANDROID_CLIENT_ID = "replace-with-your-google-android-client-id.apps.googleusercontent.com";

const MUSCLE_GROUPS = [
  "CHEST",
  "BACK",
  "SHOULDERS",
  "BICEPS",
  "TRICEPS",
  "LEGS",
  "GLUTES",
  "CORE",
  "FULL_BODY",
  "CARDIO"
];

const DIFFICULTY_LEVELS = ["BEGINNER", "INTERMEDIATE", "ADVANCED"];

const colors = {
  green: "#4ADE80",
  orange: "#F97316",
  danger: "#EF4444",
  text: "#F8FAFC",
  muted: "#94A3B8"
};

async function apiRequest(path, method = "GET", body = null, token = null) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    method,
    headers: {
      Accept: "application/json",
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {})
    },
    body: body ? JSON.stringify(body) : null
  });

  const raw = await response.text();
  let data = null;
  if (raw) {
    try {
      data = JSON.parse(raw);
    } catch (error) {
      data = raw;
    }
  }

  if (!response.ok) {
    const validation = data?.validationErrors
      ? Object.entries(data.validationErrors).map(([field, error]) => `${field}: ${error}`).join("\n")
      : "";
    const message = validation || data?.message || data?.error || raw || `Request failed with status ${response.status}`;
    throw new Error(message);
  }

  return data;
}

function toNumber(value, fallback = 0) {
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : fallback;
}

function todayIsoDate() {
  const today = new Date();
  const year = today.getFullYear();
  const month = String(today.getMonth() + 1).padStart(2, "0");
  const day = String(today.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function estimateOneRepMax(weight, reps) {
  const numericWeight = Number(weight);
  const numericReps = Number(reps);
  if (!Number.isFinite(numericWeight) || !Number.isFinite(numericReps) || numericWeight <= 0 || numericReps <= 0) {
    return 0;
  }
  return Math.round(numericWeight * (1 + numericReps / 30));
}

function formatCompactNumber(value) {
  const numeric = Number(value) || 0;
  if (numeric >= 1000) {
    return `${(numeric / 1000).toFixed(numeric >= 10000 ? 0 : 1)}k`;
  }
  return String(Math.round(numeric));
}

function getGreeting() {
  const hour = new Date().getHours();
  if (hour < 12) return "Good morning";
  if (hour < 18) return "Good afternoon";
  return "Good evening";
}

function sortByDateAsc(items) {
  return [...items].sort((a, b) => String(a.date || a.sessionDate || "").localeCompare(String(b.date || b.sessionDate || "")));
}

function sortByDateDesc(items) {
  return [...items].sort((a, b) => String(b.date || b.sessionDate || "").localeCompare(String(a.date || a.sessionDate || "")));
}

export default function App() {
  const [token, setToken] = useState(null);
  const [user, setUser] = useState(null);
  const [screen, setScreen] = useState("splash");
  const [loading, setLoading] = useState(false);
  const [editingExercise, setEditingExercise] = useState(null);
  const [selectedPlan, setSelectedPlan] = useState(null);

  const [googleRequest, googleResponse, promptGoogle] = Google.useIdTokenAuthRequest({
    clientId: GOOGLE_WEB_CLIENT_ID,
    webClientId: GOOGLE_WEB_CLIENT_ID,
    androidClientId: GOOGLE_ANDROID_CLIENT_ID
  });

  useEffect(() => {
    async function restoreSession() {
      const savedToken = await AsyncStorage.getItem("jwtToken");
      const savedUser = await AsyncStorage.getItem("currentUser");
      setToken(savedToken);
      setUser(savedUser ? JSON.parse(savedUser) : null);
      setScreen(savedToken ? "home" : "login");
    }
    restoreSession();
  }, []);

  useEffect(() => {
    const idToken = googleResponse?.params?.id_token || googleResponse?.authentication?.idToken;
    if (googleResponse?.type === "success" && idToken) {
      handleGoogleLogin(idToken);
    }
  }, [googleResponse]);

  const authedRequest = (path, method = "GET", body = null) => apiRequest(path, method, body, token);

  async function saveAuth(authResponse) {
    const nextToken = authResponse?.token || authResponse?.accessToken;
    const nextUser = authResponse?.user || {
      id: authResponse?.id,
      fullName: authResponse?.fullName,
      email: authResponse?.email
    };

    if (!nextToken) {
      throw new Error("The backend did not return a JWT token.");
    }

    await AsyncStorage.setItem("jwtToken", nextToken);
    await AsyncStorage.setItem("currentUser", JSON.stringify(nextUser));
    setToken(nextToken);
    setUser(nextUser);
    setScreen("home");
  }

  async function run(action) {
    try {
      setLoading(true);
      await action();
    } catch (error) {
      Alert.alert("Something went wrong", error.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleGoogleLogin(idToken) {
    await run(async () => {
      const auth = await apiRequest("api/auth/google", "POST", { idToken });
      await saveAuth(auth);
    });
  }

  function startGoogleLogin() {
    if (GOOGLE_WEB_CLIENT_ID.startsWith("replace-with") || GOOGLE_ANDROID_CLIENT_ID.startsWith("replace-with")) {
      Alert.alert("Google login setup", "Add your Google client IDs in App.js before using Google login.");
      return;
    }
    promptGoogle();
  }

  async function logout() {
    await AsyncStorage.multiRemove(["jwtToken", "currentUser"]);
    setToken(null);
    setUser(null);
    setScreen("login");
  }

  const commonProps = {
    api: authedRequest,
    run,
    setScreen,
    setEditingExercise,
    setSelectedPlan
  };

  const showBottomNav = token && !["splash", "login", "register"].includes(screen);

  return (
    <AppShell loading={loading} showBottomNav={showBottomNav} activeScreen={screen} setScreen={setScreen}>
      {screen === "splash" && <SplashScreen />}
      {screen === "login" && (
        <LoginScreen
          run={run}
          saveAuth={saveAuth}
          setScreen={setScreen}
          startGoogleLogin={startGoogleLogin}
          googleDisabled={!googleRequest}
        />
      )}
      {screen === "register" && (
        <RegisterScreen
          run={run}
          saveAuth={saveAuth}
          setScreen={setScreen}
          startGoogleLogin={startGoogleLogin}
          googleDisabled={!googleRequest}
        />
      )}
      {screen === "home" && <HomeScreen user={user} api={authedRequest} run={run} setScreen={setScreen} />}
      {screen === "exercises" && <ExercisesScreen {...commonProps} />}
      {screen === "editExercise" && <ExerciseForm {...commonProps} exercise={editingExercise} />}
      {screen === "plans" && <PlansScreen {...commonProps} />}
      {screen === "createPlan" && <CreatePlanScreen {...commonProps} />}
      {screen === "planDetails" && <PlanDetailsScreen {...commonProps} plan={selectedPlan} />}
      {screen === "session" && <SessionScreen {...commonProps} />}
      {screen === "progress" && <ProgressScreen {...commonProps} />}
      {screen === "aiCoach" && <AiCoachScreen {...commonProps} />}
      {screen === "profile" && <ProfileScreen user={user} setScreen={setScreen} logout={logout} />}
    </AppShell>
  );
}

function AppShell({ children, loading, showBottomNav, activeScreen, setScreen }) {
  return (
    <SafeAreaView className="min-h-full flex-1 bg-gym-bg">
      <StatusBar barStyle="light-content" backgroundColor="#080C0F" />
      <KeyboardAvoidingView behavior={Platform.OS === "ios" ? "padding" : undefined} className="flex-1">
        <View className="min-h-full flex-1 bg-gym-bg">
          {children}
          {showBottomNav && <AppBottomNav active={screenToNavLabel(activeScreen)} setScreen={setScreen} />}
          {loading && (
            <View className="absolute inset-0 z-50 items-center justify-center bg-black/60">
              <View className="rounded-lg border border-gym-line bg-gym-panel px-7 py-6">
                <ActivityIndicator color={colors.green} size="large" />
                <Text className="mt-3 text-sm font-bold text-gym-muted">Working...</Text>
              </View>
            </View>
          )}
        </View>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

function Page({ children }) {
  const { width } = useWindowDimensions();
  const horizontalPadding = width < 340 ? 14 : width < 390 ? 20 : 24;
  const topPadding = width < 340 ? 14 : 22;

  return (
    <ScrollView className="flex-1 bg-gym-bg" showsVerticalScrollIndicator={false}>
      <View
        className="mx-auto w-full"
        style={{
          maxWidth: Math.min(width, 430),
          paddingHorizontal: horizontalPadding,
          paddingTop: topPadding,
          paddingBottom: 118
        }}
      >
        {children}
      </View>
    </ScrollView>
  );
}

function SplashScreen() {
  return (
    <View className="flex-1 items-center justify-center bg-gym-bg px-8">
      <View className="h-20 w-20 items-center justify-center rounded-lg border border-gym-line bg-gym-panel">
        <Text className="text-3xl font-black text-gym-green">GT</Text>
      </View>
      <Text className="mt-6 text-2xl font-black text-gym-text">Gym Tracker</Text>
      <Text className="mt-2 text-center text-sm font-semibold text-gym-muted">Loading your training workspace</Text>
    </View>
  );
}

function LoginScreen({ run, saveAuth, setScreen, startGoogleLogin, googleDisabled }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  function login() {
    run(async () => {
      const auth = await apiRequest("api/auth/login", "POST", { email, password });
      await saveAuth(auth);
    });
  }

  return (
    <Page>
      <AuthHero title="Gym Tracker" subtitle="Track workouts, measure progress, and build stronger training habits." />
      <Panel>
        <PanelTitle title="Sign in" />
        <Field label="Email" value={email} onChangeText={setEmail} autoCapitalize="none" keyboardType="email-address" />
        <Field label="Password" value={password} onChangeText={setPassword} secureTextEntry />
        <PrimaryButton title="Login" onPress={login} />
        <OutlineButton title="Continue with Google" onPress={startGoogleLogin} disabled={googleDisabled} />
        <InlineLink text="Create a new account" onPress={() => setScreen("register")} />
      </Panel>
    </Page>
  );
}

function RegisterScreen({ run, saveAuth, setScreen, startGoogleLogin, googleDisabled }) {
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [code, setCode] = useState("");

  function requestCode() {
    run(async () => {
      await apiRequest("api/auth/register/request-code", "POST", { fullName, email, password });
      Alert.alert("Code sent", "Check your email and enter the verification code.");
    });
  }

  function verifyAndRegister() {
    run(async () => {
      const auth = await apiRequest("api/auth/register/verify", "POST", { fullName, email, password, code });
      await saveAuth(auth);
    });
  }

  return (
    <Page>
      <AuthHero title="Gym Tracker" subtitle="Create your account, verify email, and start training with structure." />
      <Panel>
        <PanelTitle title="Create account" />
        <Field label="Full name" value={fullName} onChangeText={setFullName} />
        <Field label="Email" value={email} onChangeText={setEmail} autoCapitalize="none" keyboardType="email-address" />
        <Field label="Password" value={password} onChangeText={setPassword} secureTextEntry />
        <PrimaryButton title="Send verification code" onPress={requestCode} />
        <Field label="Verification code" value={code} onChangeText={setCode} keyboardType="number-pad" />
        <PrimaryButton title="Verify and register" onPress={verifyAndRegister} tone="orange" />
        <OutlineButton title="Register with Google" onPress={startGoogleLogin} disabled={googleDisabled} />
        <InlineLink text="Already have an account?" onPress={() => setScreen("login")} />
      </Panel>
    </Page>
  );
}

function HomeScreen({ user, api, run, setScreen }) {
  const { width } = useWindowDimensions();
  const compact = width < 380;
  const [plans, setPlans] = useState([]);
  const [exercises, setExercises] = useState([]);
  const [progress, setProgress] = useState([]);
  const [sessions, setSessions] = useState([]);
  const firstName = user?.fullName?.split(" ")?.[0] || "Athlete";

  useEffect(() => {
    run(async () => {
      const [planData, exerciseData, progressData, sessionData] = await Promise.all([
        api("api/workout-plans"),
        api("api/exercises"),
        api("api/progress"),
        api("api/sessions")
      ]);
      setPlans(Array.isArray(planData) ? planData : []);
      setExercises(Array.isArray(exerciseData) ? exerciseData : []);
      setProgress(Array.isArray(progressData) ? progressData : []);
      setSessions(Array.isArray(sessionData) ? sessionData : []);
    });
  }, []);

  const focusPlan = plans.find((plan) => (plan.exercises || plan.workoutExercises || []).length > 0) || plans[0];
  const focusExercises = focusPlan ? (focusPlan.exercises || focusPlan.workoutExercises || []) : [];
  const visibleExercises = focusExercises.length > 0
    ? focusExercises.slice(0, 3).map((item) => ({
        name: item.exerciseName || item.exercise?.name || "Exercise",
        details: `${item.muscleGroup || "Plan"} | ${item.sets || "-"} x ${item.reps || "-"}`
      }))
    : exercises.slice(0, 3).map((exercise) => ({
        name: exercise.name,
        details: `${exercise.muscleGroup || "Exercise"} | ${exercise.difficultyLevel || "Level"}`
      }));
  const estimatedDuration = focusExercises.length > 0 ? focusExercises.length * 12 + 15 : 0;
  const totalVolume = progress.reduce((sum, log) => sum + (Number(log.weight) || 0) * (Number(log.reps) || 0) * (Number(log.sets) || 0), 0);
  const recentSession = sortByDateDesc(sessions)[0];
  const toolActions = [
    ["AI Coach", "Generate a complete plan", "aiCoach", "orange"],
    ["Exercises", "Manage your movement library", "exercises", "green"]
  ];

  return (
    <Page>
      <Text className="text-base text-gym-muted w-[380px]">{getGreeting()}, <span className=" text-orange-300">{firstName} </span></Text>
      <Text className="mt-3 font-black text-gym-text" style={{ fontSize: compact ? 29 : 32, lineHeight: compact ? 35 : 39 }}>
        Ready to train?
      </Text>

      <View className="mt-5 rounded-3xl bg-[#103A21] px-6 py-6">
        <Text className="text-sm font-black text-gym-green">{focusPlan ? "Today's Focus" : "Start Here"}</Text>
        <View className="mt-5 flex-row items-center justify-between">
          <View className="flex-1 pr-3">
            <Text className="text-3xl font-black text-gym-text">{focusPlan?.title || "Create a Plan"}</Text>
            <Text className="mt-2 text-base text-gym-text">
              {focusPlan ? `${focusExercises.length} exercises | ${recentSession?.durationMinutes || estimatedDuration || 0} min` : `${exercises.length} exercises ready`}
            </Text>
          </View>
          <Pressable className="rounded-2xl bg-gym-orange px-6 py-4" onPress={() => setScreen(focusPlan ? "session" : "createPlan")}>
            <Text className="font-black text-black">{focusPlan ? "Start" : "Plan"}</Text>
          </Pressable>
        </View>
      </View>

      <View className="mt-6 flex-row" style={{ gap: compact ? 8 : 12 }}>
        <Metric label="Plans" value={plans.length} accent="green" />
        <Metric label="Volume" value={formatCompactNumber(totalVolume)} accent="orange" />
        <Metric label="Logs" value={progress.length} accent="green" />
      </View>

      <SectionHeader title="Next Exercises" />
      <View>
        {visibleExercises.map((exercise, index) => (
          <View key={`${exercise.name}-${index}`} className="mb-3 w-full flex-row items-center rounded-2xl border border-gym-line bg-gym-panel px-5 py-4">
            <View className={`mr-4 h-5 w-5 rounded-full ${index % 2 === 1 ? "bg-gym-orange" : "bg-gym-green"}`} />
            <View className="flex-1">
              <Text className="text-base font-black text-gym-text">{exercise.name}</Text>
              <Text className="mt-1 text-xs text-gym-muted">{exercise.details}</Text>
            </View>
          </View>
        ))}
        {visibleExercises.length === 0 && <EmptyState text="No exercises yet. Add exercises or ask AI Coach to create a plan." />}
      </View>

      <SectionHeader title="Tools" />
      <View>
        {toolActions.map(([title, subtitle, target, accent]) => (
          <Pressable key={target} className="mb-3 flex-row items-center rounded-2xl border border-gym-line bg-gym-panel px-5 py-4" onPress={() => setScreen(target)}>
            <View className={`mr-4 h-5 w-5 rounded-full ${accent === "orange" ? "bg-gym-orange" : "bg-gym-green"}`} />
            <View className="flex-1">
              <Text className="text-base font-black text-gym-text">{title}</Text>
              <Text className="mt-1 text-xs text-gym-muted">{subtitle}</Text>
            </View>
            <Text className="text-lg font-black text-gym-muted">&gt;</Text>
          </Pressable>
        ))}
      </View>

    </Page>
  );
}

function ExercisesScreen({ api, run, setScreen, setEditingExercise }) {
  const [exercises, setExercises] = useState([]);

  async function load() {
    const data = await api("api/exercises");
    setExercises(Array.isArray(data) ? data : []);
  }

  useEffect(() => {
    run(load);
  }, []);

  function remove(id) {
    run(async () => {
      await api(`api/exercises/${id}`, "DELETE");
      await load();
    });
  }

  return (
    <ListScreen
      title="Exercises"
      subtitle="Your private movement library"
      onBack={() => setScreen("home")}
      actionTitle="Add Exercise"
      onAction={() => {
        setEditingExercise(null);
        setScreen("editExercise");
      }}
    >
      {exercises.map((exercise) => (
        <Card key={exercise.id}>
          <View className="flex-row items-start">
            <View className="mr-3 h-10 w-10 items-center justify-center rounded-lg bg-gym-orange/15">
              <Text className="font-black text-gym-orange">{exercise.name?.slice(0, 2)?.toUpperCase() || "EX"}</Text>
            </View>
            <View className="flex-1">
              <Text className="text-lg font-black text-gym-text">{exercise.name}</Text>
              <Text className="mt-1 text-xs font-black uppercase text-gym-green">{exercise.muscleGroup} / {exercise.difficultyLevel}</Text>
              {!!exercise.description && <Text className="mt-2 text-sm leading-5 text-gym-muted">{exercise.description}</Text>}
            </View>
          </View>
          <View className="mt-4 flex-row">
            <SmallButton
              title="Edit"
              onPress={() => {
                setEditingExercise(exercise);
                setScreen("editExercise");
              }}
            />
            <SmallButton title="Delete" onPress={() => remove(exercise.id)} tone="danger" />
          </View>
        </Card>
      ))}
      {exercises.length === 0 && <EmptyState text="No exercises yet. Add one and it will appear in plan creation." />}
    </ListScreen>
  );
}

function ExerciseForm({ api, run, setScreen, exercise }) {
  const [name, setName] = useState(exercise?.name || "");
  const [muscleGroup, setMuscleGroup] = useState(exercise?.muscleGroup || MUSCLE_GROUPS[0]);
  const [difficultyLevel, setDifficultyLevel] = useState(exercise?.difficultyLevel || DIFFICULTY_LEVELS[0]);
  const [description, setDescription] = useState(exercise?.description || "");

  function save() {
    run(async () => {
      const body = { name, muscleGroup, difficultyLevel, description };
      if (exercise?.id) {
        await api(`api/exercises/${exercise.id}`, "PUT", body);
      } else {
        await api("api/exercises", "POST", body);
      }
      setScreen("exercises");
    });
  }

  return (
    <Page>
      <TopBar title={exercise ? "Update Exercise" : "Add Exercise"} onBack={() => setScreen("exercises")} />
      <Panel>
        <Field label="Exercise name" className="w-[340px]" value={name} onChangeText={setName} />
        <PickerField label="Muscle group" value={muscleGroup} onValueChange={setMuscleGroup} options={MUSCLE_GROUPS} />
        <PickerField label="Difficulty" value={difficultyLevel} onValueChange={setDifficultyLevel} options={DIFFICULTY_LEVELS} />
        <Field label="Description" value={description} onChangeText={setDescription} multiline />
        <PrimaryButton title={exercise ? "Save Changes" : "Create Exercise"} onPress={save} />
      </Panel>
    </Page>
  );
}

function PlansScreen({ api, run, setScreen, setSelectedPlan }) {
  const [plans, setPlans] = useState([]);

  async function load() {
    const data = await api("api/workout-plans");
    setPlans(Array.isArray(data) ? data : []);
  }

  useEffect(() => {
    run(load);
  }, []);

  function remove(id) {
    run(async () => {
      await api(`api/workout-plans/${id}`, "DELETE");
      await load();
    });
  }

  const primaryPlan = plans[0];
  const primaryPlanExercises = primaryPlan ? (primaryPlan.exercises || primaryPlan.workoutExercises || []) : [];
  const libraryProgress = Math.min(100, Math.max(0, plans.length * 20));

  return (
    <Page>
      <Text className="text-3xl font-black text-gym-text">Workout Plans</Text>
      <Text className="mt-1 text-base font-black text-gym-green">{plans.length} saved {plans.length === 1 ? "plan" : "plans"}</Text>

      <View className="mt-6 rounded-3xl border border-gym-line bg-gym-panel px-6 py-6">
        <Text className="text-sm text-gym-muted">{primaryPlan ? "Current Plan" : "Plan Library"}</Text>
        <Text className="mt-3 text-2xl font-black text-gym-text">{primaryPlan?.title || "Create your first workout plan"}</Text>
        <Text className="mt-2 text-sm text-gym-muted">
          {primaryPlan ? `${primaryPlanExercises.length} exercises in this plan` : "Add exercises first, then build a plan from them."}
        </Text>
        <View className="mt-5 h-2 overflow-hidden rounded-full bg-[#2B3A40]">
          <View className="h-2 rounded-full bg-gym-green" style={{ width: `${libraryProgress}%` }} />
        </View>
        <Text className="mt-2 text-right text-xs text-gym-muted">{plans.length > 0 ? `${plans.length} plans saved` : "0 plans saved"}</Text>
      </View>

      <SectionHeader title="Exercises" />
      {plans.map((plan) => {
        const count = (plan.exercises || plan.workoutExercises || []).length;
        return (
          <Card key={plan.id}>
            <View className="flex-row items-start">
              <View className="mr-3 h-10 w-10 items-center justify-center rounded-lg bg-gym-green/15">
                <Text className="font-black text-gym-green">{count}</Text>
              </View>
              <View className="flex-1">
                <Text className="text-lg font-black text-gym-text">{plan.title}</Text>
                {!!plan.description && <Text className="mt-2 text-sm leading-5 text-gym-muted">{plan.description}</Text>}
                <Text className="mt-2 text-xs font-black uppercase text-gym-green">{count} exercises</Text>
              </View>
            </View>
            <View className="mt-4 flex-row">
              <SmallButton
                title="Open"
                onPress={() => {
                  setSelectedPlan(plan);
                  setScreen("planDetails");
                }}
              />
              <SmallButton title="Delete" tone="danger" onPress={() => remove(plan.id)} />
            </View>
          </Card>
        );
      })}
      {plans.length === 0 && <EmptyState text="No plans yet. Create one and choose exercises by name." />}
      <PrimaryButton title="Create Workout Plan" onPress={() => setScreen("createPlan")} />
    </Page>
  );
}

function CreatePlanScreen({ api, run, setScreen }) {
  const { width } = useWindowDimensions();
  const twoColumns = width >= 380;
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [exercises, setExercises] = useState([]);
  const [exerciseId, setExerciseId] = useState("");
  const [sets, setSets] = useState("3");
  const [reps, setReps] = useState("10");
  const [weight, setWeight] = useState("0");
  const [restTimeSeconds, setRestTimeSeconds] = useState("60");
  const [selected, setSelected] = useState([]);

  useEffect(() => {
    run(async () => {
      const data = await api("api/exercises");
      const list = Array.isArray(data) ? data : [];
      setExercises(list);
      setExerciseId(list[0]?.id ? String(list[0].id) : "");
    });
  }, []);

  const selectedExercise = useMemo(
    () => exercises.find((item) => String(item.id) === String(exerciseId)),
    [exerciseId, exercises]
  );

  function addExerciseToPlan() {
    if (!selectedExercise) {
      Alert.alert("Choose exercise", "Create an exercise first, then add it to a plan.");
      return;
    }
    setSelected((current) => [
      ...current,
      {
        exercise: selectedExercise,
        sets: toNumber(sets, 3),
        reps: toNumber(reps, 10),
        weight: toNumber(weight, 0),
        restTimeSeconds: toNumber(restTimeSeconds, 60)
      }
    ]);
  }

  function savePlan() {
    run(async () => {
      const plan = await api("api/workout-plans", "POST", { title, description });
      for (const item of selected) {
        await api(`api/workout-plans/${plan.id}/exercises`, "POST", {
          exerciseId: item.exercise.id,
          sets: item.sets,
          reps: item.reps,
          weight: item.weight,
          restTimeSeconds: item.restTimeSeconds
        });
      }
      setScreen("plans");
    });
  }

  return (
    <Page>
      <TopBar title="Create Plan" onBack={() => setScreen("plans")} />
      <Panel>
        <Field label="Plan title" value={title} onChangeText={setTitle} />
        <Field label="Description" value={description} onChangeText={setDescription} multiline />
      </Panel>
      <Panel>
        <SectionTitle title="Add exercises" subtitle="Choose from your own exercise library." />
        <PickerField
          label="Exercise"
          value={exerciseId}
          onValueChange={setExerciseId}
          options={exercises.map((exercise) => ({ label: exercise.name, value: String(exercise.id) }))}
        />
        <View className="flex-row flex-wrap">
          <Field className={twoColumns ? "w-1/2 pr-2" : "w-full"} label="Sets" value={sets} onChangeText={setSets} keyboardType="number-pad" />
          <Field className={twoColumns ? "w-1/2 pl-2" : "w-full"} label="Reps" value={reps} onChangeText={setReps} keyboardType="number-pad" />
          <Field className={twoColumns ? "w-1/2 pr-2" : "w-full"} label="Weight" value={weight} onChangeText={setWeight} keyboardType="decimal-pad" />
          <Field className={twoColumns ? "w-1/2 pl-2" : "w-full"} label="Rest sec" value={restTimeSeconds} onChangeText={setRestTimeSeconds} keyboardType="number-pad" />
        </View>
        <OutlineButton title="Add Exercise To Plan" onPress={addExerciseToPlan} />
      </Panel>
      {selected.map((item, index) => (
        <Card key={`${item.exercise.id}-${index}`}>
          <Text className="text-lg font-black text-gym-text">{item.exercise.name}</Text>
          <Text className="mt-1 text-sm font-bold text-gym-green">{item.sets} sets / {item.reps} reps / {item.weight} kg / {item.restTimeSeconds}s rest</Text>
          <View className="mt-4">
            <SmallButton title="Remove" tone="danger" onPress={() => setSelected((current) => current.filter((_, i) => i !== index))} />
          </View>
        </Card>
      ))}
      <PrimaryButton title="Save Workout Plan" onPress={savePlan} disabled={selected.length === 0} />
    </Page>
  );
}

function PlanDetailsScreen({ plan, setScreen }) {
  const planExercises = plan?.exercises || plan?.workoutExercises || [];

  return (
    <Page>
      <TopBar title={plan?.title || "Plan Details"} onBack={() => setScreen("plans")} />
      <Panel>
        <Text className="text-base leading-6 text-gym-muted">{plan?.description || "No description"}</Text>
      </Panel>
      {planExercises.map((item) => (
        <Card key={item.id}>
          <Text className="text-lg font-black text-gym-text">{item.exerciseName || item.exercise?.name || "Exercise"}</Text>
          <Text className="mt-1 text-sm font-bold text-gym-green">{item.sets} sets / {item.reps} reps / {item.weight} kg / {item.restTimeSeconds}s rest</Text>
        </Card>
      ))}
      {planExercises.length === 0 && <EmptyState text="This plan has no exercises yet." />}
    </Page>
  );
}

function SessionScreen({ api, run, setScreen }) {
  const [plans, setPlans] = useState([]);
  const [workoutPlanId, setWorkoutPlanId] = useState("");
  const [sessionDate, setSessionDate] = useState(todayIsoDate());
  const [durationMinutes, setDurationMinutes] = useState("45");
  const [notes, setNotes] = useState("");
  const [completed, setCompleted] = useState(true);

  useEffect(() => {
    run(async () => {
      const data = await api("api/workout-plans");
      const list = Array.isArray(data) ? data : [];
      setPlans(list);
      setWorkoutPlanId(list[0]?.id ? String(list[0].id) : "");
    });
  }, []);

  function createSession() {
    run(async () => {
      await api("api/sessions", "POST", {
        workoutPlanId: toNumber(workoutPlanId),
        sessionDate,
        durationMinutes: toNumber(durationMinutes, 0),
        notes,
        completed
      });
      Alert.alert("Session saved", "Your workout session was logged.");
      setScreen("home");
    });
  }

  return (
    <Page>
      <TopBar title="Start Session" onBack={() => setScreen("home")} />
      <Panel>
        <PickerField
          label="Workout plan"
          value={workoutPlanId}
          onValueChange={setWorkoutPlanId}
          options={plans.map((plan) => ({ label: plan.title, value: String(plan.id) }))}
        />
        <Field label="Session date (YYYY-MM-DD)" value={sessionDate} onChangeText={setSessionDate} />
        <Field label="Duration minutes" value={durationMinutes} onChangeText={setDurationMinutes} keyboardType="number-pad" />
        <Field label="Notes" value={notes} onChangeText={setNotes} multiline />
        <View className="mb-4 flex-row items-center justify-between rounded-lg border border-gym-line bg-gym-bg px-4 py-3">
          <View>
            <Text className="text-sm font-black text-gym-text">Completed</Text>
            <Text className="text-xs font-semibold text-gym-muted">Mark this session as done</Text>
          </View>
          <Switch value={completed} onValueChange={setCompleted} thumbColor={completed ? colors.green : colors.muted} />
        </View>
        <PrimaryButton title="Save Session" onPress={createSession} disabled={!workoutPlanId} />
      </Panel>
    </Page>
  );
}

function ProgressScreen({ api, run, setScreen }) {
  const { width } = useWindowDimensions();
  const twoColumns = width >= 380;
  const [exercises, setExercises] = useState([]);
  const [logs, setLogs] = useState([]);
  const [exerciseId, setExerciseId] = useState("");
  const [date, setDate] = useState(todayIsoDate());
  const [weight, setWeight] = useState("");
  const [reps, setReps] = useState("");
  const [sets, setSets] = useState("");

  async function load() {
    const [exerciseData, progressData] = await Promise.all([api("api/exercises"), api("api/progress")]);
    const exerciseList = Array.isArray(exerciseData) ? exerciseData : [];
    setExercises(exerciseList);
    setExerciseId((current) => current || (exerciseList[0]?.id ? String(exerciseList[0].id) : ""));
    setLogs(Array.isArray(progressData) ? progressData : []);
  }

  useEffect(() => {
    run(load);
  }, []);

  function saveProgress() {
    run(async () => {
      await api("api/progress", "POST", {
        exerciseId: toNumber(exerciseId),
        date,
        weight: toNumber(weight),
        reps: toNumber(reps),
        sets: toNumber(sets)
      });
      setWeight("");
      setReps("");
      setSets("");
      await load();
    });
  }

  const selectedExercise = exercises.find((exercise) => String(exercise.id) === String(exerciseId));
  const selectedLogs = sortByDateAsc(logs.filter((log) => String(log.exerciseId) === String(exerciseId)));
  const recentLogs = sortByDateDesc(selectedLogs).slice(0, 4);
  const latestLog = selectedLogs[selectedLogs.length - 1];
  const firstLog = selectedLogs[0];
  const latestOneRepMax = latestLog ? estimateOneRepMax(latestLog.weight, latestLog.reps) : 0;
  const firstOneRepMax = firstLog ? estimateOneRepMax(firstLog.weight, firstLog.reps) : 0;
  const oneRepChange = latestOneRepMax - firstOneRepMax;

  return (
    <Page>
      <Text className="text-3xl font-black text-gym-text">Progress</Text>
      <Text className="mt-1 text-base font-black text-gym-green">{selectedExercise?.name || "Choose exercise"}</Text>

      <View className="mt-6 rounded-3xl border border-gym-line bg-gym-panel px-6 py-6">
        <Text className="text-sm text-gym-muted">Estimated 1RM</Text>
        <Text className="mt-5 text-4xl font-black text-gym-text">
          {latestOneRepMax || "--"} kg
        </Text>
        <Text className={`mt-2 text-base font-black ${oneRepChange >= 0 ? "text-gym-green" : "text-gym-orange"}`}>
          {selectedLogs.length > 1 ? `${oneRepChange >= 0 ? "+" : ""}${oneRepChange} kg since first log` : "Add more logs to see the trend"}
        </Text>
        <ProgressBarChart logs={selectedLogs} />
      </View>

      <SectionHeader title="Recent Logs" />
      {recentLogs.map((log, index) => (
        <Card key={log.id}>
          <View className="flex-row items-center">
            <View className={`mr-5 h-6 w-6 rounded-full ${index === 1 ? "bg-gym-orange" : "bg-gym-green"}`} />
            <View>
              <Text className="text-lg font-black text-gym-text">{log.date === todayIsoDate() ? "Today" : log.date}</Text>
              <Text className="mt-1 text-sm text-gym-muted">{log.weight} kg | {log.sets} x {log.reps}</Text>
            </View>
          </View>
        </Card>
      ))}
      {recentLogs.length === 0 && <EmptyState text="No progress logged yet for this exercise." />}

      <Panel>
        <PanelTitle title="Log New Set" />
        <PickerField
          label="Exercise"
          value={exerciseId}
          onValueChange={setExerciseId}
          options={exercises.map((exercise) => ({ label: exercise.name, value: String(exercise.id) }))}
        />
        <Field label="Date (YYYY-MM-DD)" value={date} onChangeText={setDate} />
        <View className="flex-row flex-wrap">
          <Field className={twoColumns ? "w-1/2 pr-2" : "w-full"} label="Weight" value={weight} onChangeText={setWeight} keyboardType="decimal-pad" />
          <Field className={twoColumns ? "w-1/2 pl-2" : "w-full"} label="Reps" value={reps} onChangeText={setReps} keyboardType="number-pad" />
          <Field className="w-full" label="Sets" value={sets} onChangeText={setSets} keyboardType="number-pad" />
        </View>
        <PrimaryButton title="Add Progress" onPress={saveProgress} disabled={!exerciseId} />
      </Panel>
    </Page>
  );
}

function AiCoachScreen({ api, run, setScreen }) {
  const [prompt, setPrompt] = useState("Create a beginner lower body workout plan with four exercises.");
  const [result, setResult] = useState(null);

  function createWithAi() {
    run(async () => {
      const cleanPrompt = prompt.trim();
      if (!cleanPrompt) {
        throw new Error("Write a prompt before generating a workout plan.");
      }
      const data = await api("api/ai/workout-plan", "POST", { prompt: cleanPrompt });
      setResult(data);
      Alert.alert("Plan created", "The AI coach created exercises and attached them to a workout plan.");
    });
  }

  return (
    <Page>
      <TopBar title="AI Coach" onBack={() => setScreen("home")} />
      <Panel>
        <View className="mb-4 rounded-lg border border-gym-green/30 bg-gym-green/10 p-4">
          <Text className="text-sm font-black uppercase text-gym-green">Mistral workout builder</Text>
          <Text className="mt-2 text-sm leading-5 text-gym-muted">Describe the target muscle group, difficulty, and number of exercises. The backend creates the exercises, plan, and associations.</Text>
        </View>
        <Field label="Prompt" value={prompt} onChangeText={setPrompt} multiline />
        <PrimaryButton title="Generate Plan" onPress={createWithAi} />
      </Panel>
      {result && (
        <Card>
          <Text className="text-xl font-black text-gym-text">{result.title || result.planTitle || "Generated plan"}</Text>
          {!!result.description && <Text className="mt-2 text-sm leading-5 text-gym-muted">{result.description}</Text>}
          {(result.exercises || result.workoutExercises || []).map((item, index) => (
            <View key={`${item.id || item.name || index}`} className="mt-3 rounded-lg bg-gym-bg px-4 py-3">
              <Text className="font-black text-gym-green">{index + 1}. {item.name || item.exerciseName || item.exercise?.name}</Text>
            </View>
          ))}
        </Card>
      )}
    </Page>
  );
}

function ProfileScreen({ user, setScreen, logout }) {
  const initials = user?.fullName?.slice(0, 2)?.toUpperCase() || "GU";

  return (
    <Page>
      <TopBar title="Profile" onBack={() => setScreen("home")} />
      <Panel>
        <View className="flex-row items-center">
          <View className="mr-4 h-16 w-16 flex-shrink-0 items-center justify-center rounded-2xl bg-gym-green/15">
            <Text className="text-2xl font-black text-gym-green">{initials}</Text>
          </View>
          <View className="min-w-0 flex-1">
            <Text className="text-2xl font-black text-gym-text" numberOfLines={1}>{user?.fullName || "Gym user"}</Text>
            <Text className="mt-2 text-base text-gym-muted" numberOfLines={2}>{user?.email || "No email available"}</Text>
          </View>
        </View>
        <View className="mt-6 w-[340px]">
          <OutlineButton title="Logout" onPress={logout} />
        </View>
      </Panel>
    </Page>
  );
}

function ListScreen({ title, subtitle, onBack, actionTitle, onAction, children }) {
  return (
    <Page>
      <TopBar title={title} subtitle={subtitle} onBack={onBack} />
      <PrimaryButton title={actionTitle} onPress={onAction} />
      <View className="mt-2">{children}</View>
    </Page>
  );
}

function AuthHero({ title, subtitle }) {
  const { width } = useWindowDimensions();
  const compact = width < 380;

  return (
    <View className="mb-9 mt-10">
      <View className="h-16 w-16 items-center justify-center rounded-3xl bg-[#123A25]">
        <Text className="text-2xl font-black text-gym-green">GT</Text>
      </View>
      <Text className="mt-9 font-black text-gym-text" style={{ fontSize: compact ? 30 : 34, lineHeight: compact ? 36 : 40 }}>{title}</Text>
      <Text className="mt-2 text-base leading-6 text-gym-muted">{subtitle}</Text>
    </View>
  );
}

function TopBar({ title, subtitle, onBack }) {
  const { width } = useWindowDimensions();
  const compact = width < 380;

  return (
    <View className={`mb-5 ${compact ? "" : "flex-row items-center"}`}>
      <Pressable className={`${compact ? "mb-3 self-start" : "mr-3"} rounded-lg border border-gym-line bg-gym-panel px-4 py-3 active:bg-gym-card`} onPress={onBack}>
        <Text className="text-sm font-black text-gym-green">Back</Text>
      </Pressable>
      <View className="flex-1">
        <Text className="font-black text-gym-text" style={{ fontSize: compact ? 26 : 30, lineHeight: compact ? 31 : 36 }}>{title}</Text>
        {!!subtitle && <Text className="mt-1 text-sm font-semibold text-gym-muted">{subtitle}</Text>}
      </View>
    </View>
  );
}

function Panel({ children }) {
  const { width } = useWindowDimensions();
  return <View className="mb-4 rounded-3xl border border-gym-line bg-gym-panel" style={{ padding: width < 360 ? 20 : 24 }}>{children}</View>;
}

function Card({ children }) {
  const { width } = useWindowDimensions();
  return <View className="mb-3 rounded-2xl border border-gym-line bg-gym-panel" style={{ padding: width < 360 ? 14 : 16 }}>{children}</View>;
}

function Metric({ label, value, accent = "green" }) {
  return (
    <View className="flex-1 rounded-2xl border border-gym-line bg-gym-panel px-4 py-4">
      <Text className="text-xs font-black uppercase text-gym-muted">{label}</Text>
      <Text className="mt-3 text-2xl font-black text-gym-text">{value}</Text>
      <View className={`mt-1 h-1 w-9 rounded-full ${accent === "orange" ? "bg-gym-orange" : "bg-gym-green"}`} />
    </View>
  );
}

function ProgressBarChart({ logs }) {
  const points = sortByDateAsc(logs)
    .slice(-6)
    .map((log) => ({
      label: String(log.date || "").slice(5) || "Log",
      value: estimateOneRepMax(log.weight, log.reps),
      volume: (Number(log.weight) || 0) * (Number(log.reps) || 0) * (Number(log.sets) || 0)
    }))
    .filter((point) => point.value > 0);

  if (points.length === 0) {
    return (
      <View className="mt-7 rounded-2xl border border-dashed border-gym-line px-4 py-6">
        <Text className="text-center text-sm font-semibold text-gym-muted">No chart yet. Save progress logs to build a real trend.</Text>
      </View>
    );
  }

  const max = Math.max(...points.map((point) => point.value));
  const min = Math.min(...points.map((point) => point.value));
  const range = Math.max(max - min, 1);

  return (
    <View className="mt-7">
      <View className="h-28 flex-row items-end justify-between rounded-2xl bg-gym-bg px-3 pb-3 pt-4">
        {points.map((point, index) => {
          const height = 28 + ((point.value - min) / range) * 58;
          const isLatest = index === points.length - 1;
          return (
            <View key={`${point.label}-${index}`} className="items-center">
              <Text className="mb-2 text-[10px] font-black text-gym-muted">{point.value}</Text>
              <View
                className={`w-7 rounded-t-2xl ${isLatest ? "bg-gym-green" : "bg-gym-orange"}`}
                style={{ height }}
              />
            </View>
          );
        })}
      </View>
      <View className="mt-2 flex-row justify-between px-3">
        {points.map((point, index) => (
          <Text key={`${point.label}-label-${index}`} className="text-[10px] font-bold text-gym-muted">{point.label}</Text>
        ))}
      </View>
      <Text className="mt-3 text-xs text-gym-muted">Bars show estimated 1RM from your saved weight and reps.</Text>
    </View>
  );
}

function screenToNavLabel(screen) {
  if (screen === "plans" || screen === "createPlan" || screen === "planDetails") return "Plans";
  if (screen === "aiCoach") return "AI";
  if (screen === "profile") return "Profile";
  if (screen === "progress") return "Stats";
  return "Home";
}

function Chip({ text, tone }) {
  return (
    <View className={`mb-2 mr-3 rounded-full px-4 py-2 ${tone === "orange" ? "bg-gym-orange/10" : "bg-gym-green/10"}`}>
      <Text className={`text-xs font-black ${tone === "orange" ? "text-gym-orange" : "text-gym-green"}`}>{text}</Text>
    </View>
  );
}

function PanelTitle({ title }) {
  return <Text className="mb-6 text-2xl font-black text-gym-text">{title}</Text>;
}

function SectionHeader({ title }) {
  return <Text className="mb-4 mt-9 text-2xl font-black text-gym-text">{title}</Text>;
}

function AppBottomNav({ active, setScreen }) {
  const tabs = [
    ["Home", "home"],
    ["Profile", "profile"],
    ["Plans", "plans"],
    ["AI", "aiCoach"],
    ["Stats", "progress"]
  ];

  return (
    <View className="absolute bottom-0 left-0 right-0 z-40 border-t border-gym-line bg-gym-panel px-1 pb-2 pt-2">
      <View className="w-full flex-row items-center justify-between">
      {tabs.map(([label, target]) => {
        const isActive = active === label;
        return (
          <Pressable
            key={label}
            onPress={() => setScreen(target)}
            className={`min-w-[56px] flex-1 items-center rounded-full px-2 py-2 ${isActive ? "bg-gym-green/20" : ""}`}
          >
            <Text className={`text-[11px] font-black ${isActive ? "text-gym-green" : "text-gym-muted"}`}>{label}</Text>
          </Pressable>
        );
      })}
      </View>
    </View>
  );
}

function SectionTitle({ title, subtitle }) {
  return (
    <View className="mb-4">
      <Text className="text-xl font-black text-gym-text">{title}</Text>
      {!!subtitle && <Text className="mt-1 text-sm text-gym-muted">{subtitle}</Text>}
    </View>
  );
}

function EmptyState({ text }) {
  return (
    <View className="mt-3 rounded-lg border border-dashed border-gym-line bg-gym-panel px-4 py-6">
      <Text className="text-center text-sm font-semibold text-gym-muted">{text}</Text>
    </View>
  );
}

function Field({ label, className = "", ...props }) {
  const { width } = useWindowDimensions();
  const inputHeight = props.multiline ? 112 : width < 360 ? 46 : 50;

  return (
    <View className={`mb-4 ${className}`}>
      <Text className="mb-2 text-xs font-black uppercase text-gym-muted">{label}</Text>
      <TextInput
        placeholderTextColor={colors.muted}
        className={`rounded-2xl border border-gym-line bg-gym-card px-5 text-base text-gym-text ${props.multiline ? "py-3" : ""}`}
        style={{ minHeight: inputHeight }}
        textAlignVertical={props.multiline ? "top" : "center"}
        {...props}
      />
    </View>
  );
}

function PickerField({ label, value, onValueChange, options }) {
  const [open, setOpen] = useState(false);
  const { height, width } = useWindowDimensions();
  const normalizedOptions = (options || []).map((option) =>
    typeof option === "string" ? { label: option, value: option } : option
  );
  const selected = normalizedOptions.find((item) => String(item.value) === String(value));
  const disabled = normalizedOptions.length === 0;
  const modalMaxHeight = Math.min(height * 0.72, 520);

  return (
    <View className="mb-4">
      <Text className="mb-2 text-xs font-black uppercase text-gym-muted">{label}</Text>
      <Pressable
        disabled={disabled}
        onPress={() => setOpen(true)}
        className={`min-h-12 flex-row items-center justify-between rounded-2xl border border-gym-line bg-gym-card px-5 py-4 ${disabled ? "opacity-50" : ""}`}
      >
        <Text
          className={`mr-3 flex-1 text-base font-bold ${selected ? "text-gym-text" : "text-gym-muted"}`}
          numberOfLines={1}
          ellipsizeMode="tail"
        >
          {selected?.label || "No options available"}
        </Text>
        <Text className="text-lg font-black text-gym-green">v</Text>
      </Pressable>

      <Modal visible={open} transparent animationType="fade" onRequestClose={() => setOpen(false)}>
        <View className="flex-1 justify-end bg-black/70">
          <Pressable className="absolute inset-0" onPress={() => setOpen(false)} />
          <View
            className="w-full rounded-t-3xl border border-gym-line bg-gym-panel px-5 pb-6 pt-5"
            style={{ maxHeight: modalMaxHeight, width }}
          >
            <View className="mb-4 flex-row items-center justify-between">
              <View className="flex-1 pr-3">
                <Text className="text-xs font-black uppercase text-gym-green">Choose option</Text>
                <Text className="mt-1 text-2xl font-black text-gym-text">{label}</Text>
              </View>
              <Pressable className="rounded-2xl border border-gym-line bg-gym-bg px-4 py-3" onPress={() => setOpen(false)}>
                <Text className="font-black text-gym-green">Close</Text>
              </Pressable>
            </View>

            <ScrollView showsVerticalScrollIndicator={false}>
              {normalizedOptions.map((item) => {
                const isSelected = String(item.value) === String(value);
                return (
                  <Pressable
                    key={String(item.value)}
                    className={`mb-2 rounded-2xl border px-4 py-4 ${
                      isSelected ? "border-gym-green bg-gym-green/15" : "border-gym-line bg-gym-bg"
                    }`}
                    onPress={() => {
                      onValueChange(item.value);
                      setOpen(false);
                    }}
                  >
                    <Text className={`text-base font-black ${isSelected ? "text-gym-green" : "text-gym-text"}`}>
                      {item.label}
                    </Text>
                  </Pressable>
                );
              })}
            </ScrollView>
          </View>
        </View>
      </Modal>
    </View>
  );
}

function PrimaryButton({ title, onPress, disabled, tone }) {
  const bg = tone === "orange" ? "bg-gym-orange" : "bg-gym-green";
  return (
    <Pressable
      onPress={disabled ? undefined : onPress}
      className={`mb-3 min-h-12 items-center justify-center rounded-2xl px-5 py-4 active:opacity-90 ${bg} ${disabled ? "opacity-40" : ""}`}
    >
      <Text className="text-base font-black text-black">{title}</Text>
    </Pressable>
  );
}

function OutlineButton({ title, onPress, disabled }) {
  return (
    <Pressable
      onPress={disabled ? undefined : onPress}
      className={`mb-3 min-h-12 items-center justify-center rounded-2xl border border-gym-green px-5 py-4 active:bg-gym-green/10 ${disabled ? "opacity-40" : ""}`}
    >
      <Text className="text-base font-black text-gym-green">{title}</Text>
    </Pressable>
  );
}

function SmallButton({ title, onPress, tone }) {
  const style = tone === "danger" ? "bg-gym-danger" : "bg-gym-bg border border-gym-line";
  return (
    <Pressable onPress={onPress} className={`mr-2 rounded-lg px-4 py-3 active:opacity-80 ${style}`}>
      <Text className="text-sm font-black text-gym-text">{title}</Text>
    </Pressable>
  );
}

function InlineLink({ text, onPress }) {
  return (
    <Pressable onPress={onPress} className="items-center py-3">
      <Text className="text-sm font-black text-gym-text">{text}</Text>
    </Pressable>
  );
}
