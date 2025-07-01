-- Identify all tables with columns referring to user_id that need to be changed
-- Step 1: Create a function to safely convert integer to UUID
CREATE OR REPLACE FUNCTION safe_int_to_uuid(i integer) RETURNS uuid AS $$
BEGIN
    -- This creates a deterministic UUID from an integer
    -- Format: 00000000-0000-0000-0000-XXXXXXXXXXXX where X is the integer padded with zeros
    RETURN ('00000000-0000-0000-0000-' || lpad(i::text, 12, '0'))::uuid;
EXCEPTION
    WHEN OTHERS THEN
        RETURN '00000000-0000-0000-0000-000000000000'::uuid;
    END;
$$ LANGUAGE plpgsql;

-- Step 2: Create the tokens table if it doesn't exist
-- The User entity expects a tokens table with UUID references
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_tables WHERE schemaname = 'public' AND tablename = 'tokens') THEN
        CREATE TABLE public.tokens (
            id uuid PRIMARY KEY,
            token varchar(255) UNIQUE NOT NULL,
            token_type varchar(50) NOT NULL DEFAULT 'BEARER',
            revoked boolean DEFAULT FALSE,
            expired boolean DEFAULT FALSE,
            expires_at timestamp,
            user_id uuid REFERENCES public.users(id) ON DELETE CASCADE
        );
    END IF;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error creating tokens table: %', SQLERRM;
END $$;

-- Step 3: Create or update the public.users table if it doesn't exist
-- The application expects a public.users table
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_tables WHERE schemaname = 'public' AND tablename = 'users') THEN
        CREATE TABLE public.users (
            id uuid PRIMARY KEY,
            email varchar(255) NOT NULL,
            password varchar(255) NOT NULL,
            first_name varchar(255),
            last_name varchar(255),
            is_admin boolean DEFAULT FALSE,
            metadata jsonb,
            last_login_at timestamp
        );
        
        -- If there are existing auth.users, we can copy them to public.users
        INSERT INTO public.users (id, email, password, first_name, last_name, is_admin, metadata, last_login_at)
        SELECT 
            id, 
            email, 
            encrypted_password as password, 
            raw_user_meta_data->>'first_name' as first_name, 
            raw_user_meta_data->>'last_name' as last_name, 
            (role = 'admin') as is_admin,
            raw_user_meta_data as metadata,
            last_sign_in_at as last_login_at
        FROM auth.users;
    END IF;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error creating users table: %', SQLERRM;
END $$;

-- Step 4: Update all foreign keys that reference user_id to use UUID
-- For each table that has a user_id column referencing auth.users, update to reference public.users

-- This is a template for each table, which needs to be repeated for each affected table
-- Example for document_assignments table:
DO $$
BEGIN
    -- Check if the table exists and has the column
    IF EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'public' AND table_name = 'document_assignments' AND column_name = 'user_id'
    ) THEN
        -- Drop the foreign key constraint if it exists
        IF EXISTS (
            SELECT FROM pg_constraint 
            WHERE conname = 'document_assignments_user_id_fkey'
        ) THEN
            ALTER TABLE public.document_assignments DROP CONSTRAINT document_assignments_user_id_fkey;
        END IF;
        
        -- Alter the column to UUID type
        -- First create a new column as UUID
        ALTER TABLE public.document_assignments ADD COLUMN user_id_new uuid;
        
        -- Update with converted values
        UPDATE public.document_assignments 
        SET user_id_new = user_id::uuid -- Convert directly if possible
        WHERE user_id IS NOT NULL;
        
        -- Drop old column and rename new one
        ALTER TABLE public.document_assignments DROP COLUMN user_id;
        ALTER TABLE public.document_assignments RENAME COLUMN user_id_new TO user_id;
        
        -- Add foreign key constraint to public.users
        ALTER TABLE public.document_assignments 
        ADD CONSTRAINT document_assignments_user_id_fkey 
        FOREIGN KEY (user_id) REFERENCES public.users(id);
    END IF;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error updating document_assignments table: %', SQLERRM;
END $$;

-- Repeat for each affected table...
-- activity_sessions
DO $$
BEGIN
    IF EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'public' AND table_name = 'activity_sessions' AND column_name = 'user_id'
    ) THEN
        IF EXISTS (SELECT FROM pg_constraint WHERE conname = 'activity_sessions_user_id_fkey') THEN
            ALTER TABLE public.activity_sessions DROP CONSTRAINT activity_sessions_user_id_fkey;
        END IF;
        
        ALTER TABLE public.activity_sessions ADD COLUMN user_id_new uuid;
        UPDATE public.activity_sessions SET user_id_new = user_id::uuid WHERE user_id IS NOT NULL;
        ALTER TABLE public.activity_sessions DROP COLUMN user_id;
        ALTER TABLE public.activity_sessions RENAME COLUMN user_id_new TO user_id;
        
        ALTER TABLE public.activity_sessions 
        ADD CONSTRAINT activity_sessions_user_id_fkey 
        FOREIGN KEY (user_id) REFERENCES public.users(id);
    END IF;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error updating activity_sessions table: %', SQLERRM;
END $$;

-- cleanup_activities
DO $$
BEGIN
    IF EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'public' AND table_name = 'cleanup_activities' AND column_name = 'user_id'
    ) THEN
        IF EXISTS (SELECT FROM pg_constraint WHERE conname = 'cleanup_activities_user_id_fkey') THEN
            ALTER TABLE public.cleanup_activities DROP CONSTRAINT cleanup_activities_user_id_fkey;
        END IF;
        
        ALTER TABLE public.cleanup_activities ADD COLUMN user_id_new uuid;
        UPDATE public.cleanup_activities SET user_id_new = user_id::uuid WHERE user_id IS NOT NULL;
        ALTER TABLE public.cleanup_activities DROP COLUMN user_id;
        ALTER TABLE public.cleanup_activities RENAME COLUMN user_id_new TO user_id;
        
        ALTER TABLE public.cleanup_activities 
        ADD CONSTRAINT cleanup_activities_user_id_fkey 
        FOREIGN KEY (user_id) REFERENCES public.users(id);
    END IF;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error updating cleanup_activities table: %', SQLERRM;
END $$;

-- course_enrollments
DO $$
BEGIN
    IF EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'public' AND table_name = 'course_enrollments' AND column_name = 'user_id'
    ) THEN
        IF EXISTS (SELECT FROM pg_constraint WHERE conname = 'course_enrollments_user_id_fkey') THEN
            ALTER TABLE public.course_enrollments DROP CONSTRAINT course_enrollments_user_id_fkey;
        END IF;
        
        ALTER TABLE public.course_enrollments ADD COLUMN user_id_new uuid;
        UPDATE public.course_enrollments SET user_id_new = user_id::uuid WHERE user_id IS NOT NULL;
        ALTER TABLE public.course_enrollments DROP COLUMN user_id;
        ALTER TABLE public.course_enrollments RENAME COLUMN user_id_new TO user_id;
        
        ALTER TABLE public.course_enrollments 
        ADD CONSTRAINT course_enrollments_user_id_fkey 
        FOREIGN KEY (user_id) REFERENCES public.users(id);
    END IF;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error updating course_enrollments table: %', SQLERRM;
END $$;

-- quiz_attempts
DO $$
BEGIN
    IF EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'public' AND table_name = 'quiz_attempts' AND column_name = 'user_id'
    ) THEN
        IF EXISTS (SELECT FROM pg_constraint WHERE conname = 'quiz_attempts_user_id_fkey') THEN
            ALTER TABLE public.quiz_attempts DROP CONSTRAINT quiz_attempts_user_id_fkey;
        END IF;
        
        ALTER TABLE public.quiz_attempts ADD COLUMN user_id_new uuid;
        UPDATE public.quiz_attempts SET user_id_new = user_id::uuid WHERE user_id IS NOT NULL;
        ALTER TABLE public.quiz_attempts DROP COLUMN user_id;
        ALTER TABLE public.quiz_attempts RENAME COLUMN user_id_new TO user_id;
        
        ALTER TABLE public.quiz_attempts 
        ADD CONSTRAINT quiz_attempts_user_id_fkey 
        FOREIGN KEY (user_id) REFERENCES public.users(id);
    END IF;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error updating quiz_attempts table: %', SQLERRM;
END $$;

-- user_progress
DO $$
BEGIN
    IF EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'public' AND table_name = 'user_progress' AND column_name = 'user_id'
    ) THEN
        IF EXISTS (SELECT FROM pg_constraint WHERE conname = 'user_progress_user_id_fkey') THEN
            ALTER TABLE public.user_progress DROP CONSTRAINT user_progress_user_id_fkey;
        END IF;
        
        ALTER TABLE public.user_progress ADD COLUMN user_id_new uuid;
        UPDATE public.user_progress SET user_id_new = user_id::uuid WHERE user_id IS NOT NULL;
        ALTER TABLE public.user_progress DROP COLUMN user_id;
        ALTER TABLE public.user_progress RENAME COLUMN user_id_new TO user_id;
        
        ALTER TABLE public.user_progress 
        ADD CONSTRAINT user_progress_user_id_fkey 
        FOREIGN KEY (user_id) REFERENCES public.users(id);
    END IF;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error updating user_progress table: %', SQLERRM;
END $$;

-- user_subscriptions
DO $$
BEGIN
    IF EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'public' AND table_name = 'user_subscriptions' AND column_name = 'user_id'
    ) THEN
        IF EXISTS (SELECT FROM pg_constraint WHERE conname = 'user_subscriptions_user_id_fkey') THEN
            ALTER TABLE public.user_subscriptions DROP CONSTRAINT user_subscriptions_user_id_fkey;
        END IF;
        
        -- No column type change needed if already UUID
        
        -- Update the foreign key to reference public.users instead of auth.users
        ALTER TABLE public.user_subscriptions 
        ADD CONSTRAINT user_subscriptions_user_id_fkey 
        FOREIGN KEY (user_id) REFERENCES public.users(id);
    END IF;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error updating user_subscriptions table: %', SQLERRM;
END $$;
